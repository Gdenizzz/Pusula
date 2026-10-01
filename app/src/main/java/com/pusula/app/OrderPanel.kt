package com.pusula.app

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pusula.app.data.*
import java.text.SimpleDateFormat
import java.util.*

@Composable fun OrderPanel(orders: Orders, uid: String, admin: Boolean) {
    var decision by remember { mutableStateOf<Pair<Order, Boolean>?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(if (admin) "Sipariş yönetimi" else "Siparişlerim", style = MaterialTheme.typography.headlineMedium)
        Text(if (admin) "Onay sırasında fiyat ve stok tekrar kontrol edilir." else "Kamp hazırlığının durumunu buradan takip et.")
        if (orders.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        orders.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = { orders.start(uid, admin) }) { Text("Yeniden dene") } }
        orders.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        val visible = orders.list.filter { admin || it.ownerUid == uid }
        if (visible.isEmpty() && !orders.loading && orders.error == null) Text("Henüz sipariş yok.")
        visible.forEach { order ->
            Card(Modifier.fillMaxWidth().animateContentSize()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PUS-${order.id.take(8).uppercase()}", style = MaterialTheme.typography.titleMedium)
                    Surface(color = when (order.status) { "approved" -> MaterialTheme.colorScheme.primaryContainer; "rejected" -> MaterialTheme.colorScheme.errorContainer; else -> MaterialTheme.colorScheme.secondaryContainer }, shape = MaterialTheme.shapes.small) {
                        Text(when (order.status) { "approved" -> "✓ Onaylandı"; "rejected" -> "Reddedildi"; else -> "◷ Onay bekliyor" }, Modifier.padding(10.dp))
                    }
                    if (admin) Text(order.customerName)
                    if (order.createdAt > 0) Text(SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("tr-TR")).format(Date(order.createdAt)))
                    order.lines.forEach { Text("${it.name} × ${it.quantity} · ${money(it.priceKurus * it.quantity)}") }
                    HorizontalDivider()
                    Text("Toplam: ${money(order.totalKurus)}", style = MaterialTheme.typography.titleMedium)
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
