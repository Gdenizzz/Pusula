package com.pusula.app

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pusula.app.data.Campsite
import com.pusula.app.ui.camps.CampListCard

/** Map first; supporting data and filters never push the map below the first screen. */
internal fun LazyListScope.campExploreItems(
    feed: CampFeed, camps: List<Campsite>, query: String, category: String, favoritesOnly: Boolean, favoritesCount: Int,
    onQuery: (String) -> Unit, onCategory: (String) -> Unit, onFavoritesOnly: () -> Unit,
    isFavorite: (Campsite) -> Boolean, onToggleFavorite: (Campsite) -> Unit,
    onSelect: (String) -> Unit, onRefresh: () -> Unit
) {
    item(key = "turkey-camp-map") { TurkeyCampMap(camps, onSelect) }
    item { CampFeedStatus(feed, onRefresh) }
    item { OutlinedTextField(query, onQuery, label = { Text("Kamp alanı veya şehir ara") }, singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) }
    item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Tümü", "Deniz", "Göl", "Orman", "Doğa", "Tesis").forEach { value -> FilterChip(selected = category == value, onClick = { onCategory(value) }, label = { Text(value) }) }
    } }
    item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${camps.size} kamp alanı", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 14.dp))
        FilterChip(selected = favoritesOnly, onClick = onFavoritesOnly, label = { Text("Favoriler ($favoritesCount)") }, leadingIcon = {
            Icon(painterResource(if (favoritesOnly) R.drawable.ic_favorite_filled else R.drawable.ic_nav_favorite), contentDescription = null, modifier = Modifier.size(17.dp))
        })
    } }
    if (camps.isEmpty() && !feed.loading) item { InfoCard("Sonuç bulunamadı", "Aramanı veya filtreleri değiştirebilirsin.") }
    items(camps, key = { it.id }) { camp -> CampListCard(camp, isFavorite(camp), { onSelect(camp.id) }, { onToggleFavorite(camp) }) }
}
