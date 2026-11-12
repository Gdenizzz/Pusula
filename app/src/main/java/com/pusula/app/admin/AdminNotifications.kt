package com.pusula.app.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pusula.app.Heading
import com.pusula.app.orderReference
import com.pusula.app.data.*

/** Derived from the already-authorized order listener; no extra server or collection. */
internal fun LazyListScope.adminNotificationItems(
    orders: List<Order>, readIds: Set<String>, loading: Boolean, error: String?,
    onOpenOrder: (String) -> Unit, onRetry: () -> Unit
) {
    item { Heading("Bildirimler", "Siparişe dokunarak detaylarına ve onay işlemlerine ulaş.") }
    if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    if (error != null) item {
        Text(error, color = MaterialTheme.colorScheme.error)
        TextButton(onClick = onRetry) { Text("Yeniden dene") }
    }
    if (orders.isEmpty() && !loading && error == null) item {
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Henüz sipariş bildirimi yok.", style = MaterialTheme.typography.titleMedium)
                Text("Yeni siparişler burada görünecek.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    items(orders.sortedByDescending { it.createdAt }, key = { it.id }) { order ->
        val unread = order.id !in readIds
        Card(onClick = { onOpenOrder(order.id) }, modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, if (unread) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Sipariş oluşturuldu", style = MaterialTheme.typography.titleSmall, fontWeight = if (unread) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
                    if (unread) Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small) {
                        Text("Yeni", Modifier.padding(horizontal = 9.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text(orderReference(order.id), style = MaterialTheme.typography.titleMedium)
                Text("${order.customerName.ifBlank { "Müşteri" }} · ${money(order.totalKurus)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (order.createdAt > 0) Text(orderTime(order.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(when (order.status) { "approved" -> "Onaylandı"; "rejected" -> "Reddedildi"; else -> "Onay bekliyor" }, style = MaterialTheme.typography.labelMedium)
                Text("Sipariş detayını aç →", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
