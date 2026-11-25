package com.pusula.app.ui.store

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pusula.app.Heading
import com.pusula.app.OutdoorHero
import com.pusula.app.ProductPhoto
import com.pusula.app.data.Product
import com.pusula.app.data.money

internal fun androidx.compose.foundation.lazy.LazyListScope.storeItems(
    products: List<Product>, loading: Boolean, error: String?, query: String, category: String,
    onQueryChange: (String) -> Unit, onCategoryChange: (String) -> Unit,
    onSelectProduct: (String) -> Unit, favoriteProductIds: Set<String> = emptySet(), onToggleProductFavorite: (String) -> Unit = {}
) {
    item { OutdoorHero("Rotan doğa olsun.", "Kamp için ihtiyacın olan her şey bir arada.", compact = true) }
    item { OutlinedTextField(value = query, onValueChange = { onQueryChange(it) }, label = { Text("Ürün ara") }, singleLine = true, shape = RoundedCornerShape(16.dp), colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) }
    item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Tümü", "Barınma", "Mutfak", "Ekipman").forEach { name -> FilterChip(selected = category == name, onClick = { onCategoryChange(name) }, label = { Text(name) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primaryContainer, selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer), border = FilterChipDefaults.filterChipBorder(enabled = true, selected = category == name, borderColor = MaterialTheme.colorScheme.outlineVariant, selectedBorderColor = androidx.compose.ui.graphics.Color.Transparent)) }
    } }
    val filtered = products.filter { (category == "Tümü" || it.category == category) && it.name.contains(query, ignoreCase = true) }
    if (filtered.isEmpty() && !loading && error == null) item { Text(if (products.isEmpty()) "Mağazada henüz satışa açık ürün yok." else "Aramana uygun ürün bulunamadı.") }
    productGridItems(filtered, favoriteProductIds, onSelectProduct, onToggleProductFavorite)
}

internal fun androidx.compose.foundation.lazy.LazyListScope.productDetailItems(
    product: Product, quantity: Int, favorite: Boolean = false, onToggleFavorite: () -> Unit = {}, onAddToCart: () -> Unit
) {
    item { ProductPhoto(product.imageUrls.firstOrNull(), product.symbol, product.name, Modifier.fillMaxWidth().height(230.dp), detailed = true, productId = product.id) }
    item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) { Heading(product.name, product.description) }
        com.pusula.app.ui.favorites.ProductFavoriteButton(product.name, favorite, onToggleFavorite)
    } }
    item { Text("${money(product.priceKurus)} · Stok: ${product.stock}", style = MaterialTheme.typography.titleLarge) }
    item { Button(onClick = { onAddToCart() }, enabled = quantity < product.stock, modifier = Modifier.fillMaxWidth()) {
        Text(if (quantity >= product.stock) "Stok sınırına ulaşıldı" else "Sepete ekle")
    } }
}
