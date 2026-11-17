package com.pusula.app
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pusula.app.data.*

@Composable internal fun OrderCard(order: Order, admin: Boolean, busy: Boolean = false, documentBusy: Boolean = false,
    onSave: () -> Unit, onDecision: (Boolean) -> Unit) {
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
                    OutlinedButton(onClick = onSave, enabled = !documentBusy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Sipariş belgesini kaydet (PDF)") }
                    if (admin && order.status == "pending") Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onDecision(true) }, enabled = !busy) { Text("Onayla") }
                        OutlinedButton(onClick = { onDecision(false) }, enabled = !busy) { Text("Reddet") }
                    }
                }
            }
}
