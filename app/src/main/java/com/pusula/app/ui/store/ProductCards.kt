package com.pusula.app.ui.store

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pusula.app.ProductPhoto
import com.pusula.app.data.Product
import com.pusula.app.data.money
import com.pusula.app.ui.favorites.ProductFavoriteButton

@Composable private fun StoreProductCard(product: Product, modifier: Modifier = Modifier, favorite: Boolean, onToggleFavorite: () -> Unit, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.heightIn(min = 324.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .7f)), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                ProductPhoto(product.imageUrls.firstOrNull(), product.symbol, product.name, Modifier.fillMaxWidth().height(112.dp), productId = product.id)
                ProductFavoriteButton(product.name, favorite, onToggleFavorite, Modifier.align(androidx.compose.ui.Alignment.TopEnd))
            }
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

internal fun LazyListScope.productGridItems(products: List<Product>, favorites: Set<String>, onSelect: (String) -> Unit, onToggle: (String) -> Unit) {
    items(products.chunked(2), key = { row -> row.first().id }) { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { product ->
                StoreProductCard(product, Modifier.weight(1f), product.id in favorites, { onToggle(product.id) }) { onSelect(product.id) }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}
