package com.pusula.app.ui.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pusula.app.Heading
import com.pusula.app.data.Product
import com.pusula.app.ui.store.productGridItems

internal fun LazyListScope.favoriteCategories(selected: Int, onSelect: (Int) -> Unit) {
    item { Heading("Favorilerim", "Kaydettiğin ürünler ve kamp alanları.") }
    item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Ürünler", "Kamp alanları").forEachIndexed { index, title ->
            FilterChip(selected = selected == index, onClick = { onSelect(index) }, label = { Text(title) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp))
        }
    } }
}

internal fun LazyListScope.favoriteProductItems(products: List<Product>, favorites: Set<String>, loading: Boolean,
    onSelect: (String) -> Unit, onToggle: (String) -> Unit, onStore: () -> Unit) {
    val selected = products.filter { it.id in favorites && it.isOnSale }
    if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    if (!loading && selected.isEmpty()) item {
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (favorites.isEmpty()) "Henüz favori ürünün yok." else "Favori ürünlerin şu anda görüntülenemiyor.", style = MaterialTheme.typography.titleMedium)
            Text(if (favorites.isEmpty()) "Mağazada veya ürün detayında kalbe dokunarak buraya ekleyebilirsin." else "Kayıtların korunuyor. Ürün satıştan kaldırılmış veya mağaza yüklenememiş olabilir.")
            Button(onClick = onStore, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Mağazaya git") }
        } }
    }
    productGridItems(selected, favorites, onSelect, onToggle)
}
