package com.pusula.app.ui.favorites

import com.pusula.app.Heading

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pusula.app.data.Campsite

internal fun LazyListScope.favoriteCampItems(
    camps: List<Campsite>, favorites: Set<String>, loading: Boolean,
    onSelect: (String) -> Unit, onToggle: (Campsite) -> Unit, onExplore: () -> Unit
) {
    val selected = camps.distinctBy { it.id }.filter { it.id in favorites || it.name in favorites }
    item {
        Heading("Kamp alanları", "Kaydettiğin kamp alanlarını bir arada bul.")
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 12.dp))
    }
    if (selected.isEmpty() && !loading) item {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (favorites.isEmpty()) "Henüz favori kamp alanın yok." else "Kaydettiğin alanlar güncel kaynakta bulunamadı.", style = MaterialTheme.typography.titleMedium)
                Text(if (favorites.isEmpty()) "Keşfet ekranında veya kamp alanı detayında kalp düğmesine dokunarak buraya ekleyebilirsin." else "Favori kayıtların korunuyor. Keşfet bölümünden kamp verisini yenileyebilirsin.")
                Button(onClick = onExplore, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Kamp alanlarını keşfet") }
            }
        }
    }
    items(selected, key = { it.id }) { camp ->
        Card(onClick = { onSelect(camp.id) }, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(camp.city, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(camp.name, style = MaterialTheme.typography.titleLarge)
                Text(camp.facilities, style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { onSelect(camp.id) }, modifier = Modifier.fillMaxWidth()) { Text("Detayları gör →") }
                TextButton(onClick = { onToggle(camp) }, modifier = Modifier.fillMaxWidth()) { Text("♥ Favorilerden çıkar") }
            }
        }
    }
}
