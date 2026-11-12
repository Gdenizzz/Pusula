package com.pusula.app

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pusula.app.data.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable fun OrderPanel(orders: Orders, uid: String, admin: Boolean, selectedOrderId: String? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var documentOrderId by rememberSaveable { mutableStateOf<String?>(null) }
    var documentViewerUid by rememberSaveable { mutableStateOf<String?>(null) }
    var exporting by remember { mutableStateOf(false) }
    var documentMessage by remember { mutableStateOf<String?>(null) }
    var documentError by remember { mutableStateOf<String?>(null) }
    val saveDocument = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { destination ->
        val selectedId = documentOrderId
        val requestedBy = documentViewerUid
        documentOrderId = null; documentViewerUid = null
        if (destination != null) {
            val order = orders.list.firstOrNull { it.id == selectedId }
            if (requestedBy != uid || com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid != uid || order == null || (!admin && order.ownerUid != uid)) {
                documentError = "Hesap veya sipariş bilgileri değişti. Listeyi yenileyip tekrar dene."
            } else {
                exporting = true; documentError = null; documentMessage = null
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            val output = context.contentResolver.openOutputStream(destination) ?: error("PDF dosyası açılamadı.")
                            output.use { OrderDocument.write(order, it) }
                        }
                        documentMessage = "Sipariş belgesi PDF olarak kaydedildi."
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { documentError = e.message ?: "PDF kaydedilemedi. Yeniden dene." }
                    finally { exporting = false }
                }
            }
        }
    }
    var decision by remember { mutableStateOf<Pair<Order, Boolean>?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(if (selectedOrderId != null) "Sipariş detayı" else if (admin) "Sipariş yönetimi" else "Siparişlerim", style = MaterialTheme.typography.headlineMedium)
        Text(if (admin) "Onay sırasında fiyat ve stok tekrar kontrol edilir." else "Kamp hazırlığının durumunu buradan takip et.")
        documentMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        documentError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (exporting) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (orders.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        orders.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = { orders.start(uid, admin) }) { Text("Yeniden dene") } }
        orders.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        val visible = visibleOrders(orders.list, uid, admin, selectedOrderId)
        if (visible.isEmpty() && !orders.loading && orders.error == null) Text(if (selectedOrderId != null) "Bu sipariş artık mevcut değil veya görüntüleme yetkin yok. Geri dönerek bildirimlerini kontrol edebilirsin." else "Henüz sipariş yok.")
        visible.forEach { order ->
            Card(Modifier.fillMaxWidth().animateContentSize()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sipariş no: ${orderReference(order.id)}", style = MaterialTheme.typography.titleMedium)
                    Surface(color = when (order.status) { "approved" -> MaterialTheme.colorScheme.primaryContainer; "rejected" -> MaterialTheme.colorScheme.errorContainer; else -> MaterialTheme.colorScheme.secondaryContainer }, shape = MaterialTheme.shapes.small) {
                        Text(when (order.status) { "approved" -> "✓ Onaylandı"; "rejected" -> "Reddedildi"; else -> "◷ Onay bekliyor" }, Modifier.padding(10.dp))
                    }
                    if (admin) Text(order.customerName)
                    if (order.createdAt > 0) Text("${orderTime(order.createdAt)} · Türkiye saati", style = MaterialTheme.typography.bodySmall)
                    order.lines.forEach { Text("${it.name} × ${it.quantity} · ${money(it.priceKurus * it.quantity)}") }
                    HorizontalDivider()
                    Text("Toplam: ${money(order.totalKurus)}", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = {
                        documentOrderId = order.id; documentViewerUid = uid
                        documentMessage = null; documentError = null
                        saveDocument.launch(orderReference(order.id).replace(Regex("[^A-Z0-9-]"), "_") + ".pdf")
                    }, enabled = !exporting && documentOrderId == null, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Sipariş belgesini kaydet (PDF)") }
                    if (admin && order.status == "pending") Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { decision = order to true }, enabled = !orders.busy) { Text("Onayla") }
                        OutlinedButton(onClick = { decision = order to false }, enabled = !orders.busy) { Text("Reddet") }
                    }
                }
            }
        }
    }
    decision?.let { (order, approve) ->
        AlertDialog(onDismissRequest = { decision = null }, title = { Text(if (approve) "Siparişi onayla" else "Siparişi reddet") }, text = { Text(if (approve) "${money(order.totalKurus)} tutarındaki sipariş onaylanacak ve stok düşülecek." else "Sipariş reddedilecek. Stok değişmeyecek.") }, confirmButton = { TextButton(onClick = { orders.decide(order, approve); decision = null }) { Text("Onaylıyorum") } }, dismissButton = { TextButton(onClick = { decision = null }) { Text("Vazgeç") } })
    }
}
