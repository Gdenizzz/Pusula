package com.pusula.app.ui.store

import androidx.compose.runtime.Composable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pusula.app.Heading
import com.pusula.app.OutdoorHero
import com.pusula.app.ProductPhoto
import com.pusula.app.data.Product
import com.pusula.app.data.money

@Composable private fun StoreProductCard(product: Product, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.heightIn(min = 324.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .7f)), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProductPhoto(product.imageUrls.firstOrNull(), product.symbol, product.name, Modifier.fillMaxWidth().height(112.dp), productId = product.id)
            Text(product.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, minLines = 2, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(money(product.priceKurus), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(if (product.stock == 0) "Stok tükendi" else "Stok: ${product.stock}", style = MaterialTheme.typography.labelSmall, color = if (product.stock == 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text("İncele  →", Modifier.padding(horizontal = 12.dp, vertical = 9.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}

internal fun androidx.compose.foundation.lazy.LazyListScope.storeItems(
    products: List<Product>, loading: Boolean, error: String?, query: String, category: String,
    onQueryChange: (String) -> Unit, onCategoryChange: (String) -> Unit,
    onSelectProduct: (String) -> Unit
) {
    item { OutdoorHero("Rotan doğa olsun.", "Kamp için ihtiyacın olan her şey bir arada.", compact = true) }
    item { OutlinedTextField(value = query, onValueChange = { onQueryChange(it) }, label = { Text("Ürün ara") }, singleLine = true, shape = RoundedCornerShape(16.dp), colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) }
    item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Tümü", "Barınma", "Mutfak", "Ekipman").forEach { name -> FilterChip(selected = category == name, onClick = { onCategoryChange(name) }, label = { Text(name) }) }
    } }
    val filtered = products.filter { (category == "Tümü" || it.category == category) && it.name.contains(query, ignoreCase = true) }
    if (filtered.isEmpty() && !loading && error == null) item { Text(if (products.isEmpty()) "Mağazada henüz satışa açık ürün yok." else "Aramana uygun ürün bulunamadı.") }
    items(filtered.chunked(2), key = { row -> row.first().id }) { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { product ->
                StoreProductCard(product, Modifier.weight(1f)) { onSelectProduct(product.id) }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

internal fun androidx.compose.foundation.lazy.LazyListScope.productDetailItems(
    product: Product, quantity: Int, onAddToCart: () -> Unit
) {
    item { ProductPhoto(product.imageUrls.firstOrNull(), product.symbol, product.name, Modifier.fillMaxWidth().height(230.dp), detailed = true, productId = product.id) }
    item { Heading(product.name, product.description) }
    item { Text("${money(product.priceKurus)} · Stok: ${product.stock}", style = MaterialTheme.typography.titleLarge) }
    item { Button(onClick = { onAddToCart() }, enabled = quantity < product.stock, modifier = Modifier.fillMaxWidth()) {
        Text(if (quantity >= product.stock) "Stok sınırına ulaşıldı" else "Sepete ekle")
    } }
}
