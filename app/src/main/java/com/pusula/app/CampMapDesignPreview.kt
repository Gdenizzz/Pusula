package com.pusula.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pusula.app.data.Campsite

/** Layoutlib cannot render WebView; show the same province geometry without network access. */
@Composable internal fun CampMapDesignPreview(camps: List<Campsite>) {
    val marker = MaterialTheme.colorScheme.secondary
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Türkiye kamp haritası", style = MaterialTheme.typography.titleLarge)
            Text("Haritayı tek parmakla kaydır, iki parmakla yakınlaştır. + / − düğmelerini de kullanabilirsin.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {}, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Tam ekran") }
                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Türkiye'ye dön") }
            }
            Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth().height(440.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Box(Modifier.fillMaxWidth().aspectRatio(624f / 280f)) {
                        Icon(painterResource(R.drawable.preview_turkey_provinces), contentDescription = "Türkiye il sınırları", tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .55f), modifier = Modifier.fillMaxSize())
                        Canvas(Modifier.fillMaxSize()) {
                            camps.forEach { camp ->
                                val lat = camp.latitude; val lon = camp.longitude
                                if (lat != null && lon != null) {
                                    val point = Offset(((lon - 25.5) / 19.5 * size.width).toFloat(), ((42.5 - lat) / 7.0 * size.height).toFloat())
                                    drawCircle(marker, 5.dp.toPx(), point)
                                }
                            }
                        }
                    }
                    Text("Harita tasarım önizlemesi", style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp))
                }
            }
            Text("İl sınırları: geoBoundaries / OpenStreetMap (2021), CC BY-SA 2.0. Örnek kamp işaretleri yalnızca önizlemede kullanılır.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
