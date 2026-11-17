package com.pusula.app

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pusula.app.data.Campsite

/** The app and Studio use the same exploration layout; only the provided data differs. */
internal fun LazyListScope.campExploreItems(
    feed: CampFeed, camps: List<Campsite>, query: String, category: String, favoritesOnly: Boolean, favoritesCount: Int,
    onQuery: (String) -> Unit, onCategory: (String) -> Unit, onFavoritesOnly: () -> Unit,
    isFavorite: (Campsite) -> Boolean, onToggleFavorite: (Campsite) -> Unit,
    onSelect: (String) -> Unit, onRefresh: () -> Unit
) {
    item { CampFeedStatus(feed, onRefresh) }
    item(key = "turkey-camp-map") {
        if (camps.isNotEmpty()) TurkeyCampMap(camps, onSelect)
        else if (feed.error != null) InfoCard("Harita hazırlanamadı", feed.error)
        else if (feed.loading) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Kamp haritası hazırlanıyor…") }
        else InfoCard("Kamp alanı bulunamadı", "Kaynakta gösterilebilecek kamp kaydı yok.")
    }
    item { Heading("Kamp alanları", "Haritada ve listede aynı kaynaktan alınan alanlar gösterilir.") }
    item { OutlinedTextField(query, onQuery, label = { Text("Kamp alanı veya şehir ara") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
    item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Tümü", "Deniz", "Göl", "Orman", "Doğa", "Tesis").forEach { value -> FilterChip(selected = category == value, onClick = { onCategory(value) }, label = { Text(value) }) }
    } }
    item { FilterChip(selected = favoritesOnly, onClick = onFavoritesOnly, label = { Text("♥ Yalnızca favorilerim ($favoritesCount)") }) }
    if (camps.isEmpty()) item { InfoCard("Kamp alanı bulunamadı", "Arama ve filtreleri değiştirebilir veya bir kamp alanını favorilerine ekleyebilirsin.") }
    items(camps, key = { it.id }) { camp ->
        Card(Modifier.fillMaxWidth().animateContentSize().clickable { onSelect(camp.id) }) {
            Column(Modifier.padding(20.dp)) {
                Text("${camp.city} · ${camp.category}", color = MaterialTheme.colorScheme.primary)
                Text(camp.name, style = MaterialTheme.typography.titleLarge)
                Text(camp.description)
                Text(camp.recommendation, style = MaterialTheme.typography.bodySmall)
                Text("Harita ve detay →", modifier = Modifier.padding(top = 12.dp))
                TextButton(onClick = { onToggleFavorite(camp) }) { Text(if (isFavorite(camp)) "♥ Favoride" else "♡ Favoriye ekle") }
            }
        }
    }
}
