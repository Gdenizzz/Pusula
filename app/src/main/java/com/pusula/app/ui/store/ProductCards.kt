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
    Card(onClick = onClick, modifier = modifier.heightIn(min = 296.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .45f)), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                ProductPhoto(product.imageUrls.firstOrNull(), product.symbol, product.name, Modifier.fillMaxWidth().height(128.dp), productId = product.id)
                ProductFavoriteButton(product.name, favorite, onToggleFavorite, Modifier.align(androidx.compose.ui.Alignment.TopEnd))
            }
            Text(product.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, minLines = 2, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(money(product.priceKurus), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(if (product.stock == 0) "Stok tükendi" else "Stok: ${product.stock}", modifier = Modifier.weight(1f).padding(end = 8.dp), style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    color = if (product.stock == 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                Text("İncele →", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
