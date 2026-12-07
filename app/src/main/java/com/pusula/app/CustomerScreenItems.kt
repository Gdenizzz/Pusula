                                                                                                                package com.pusula.app
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pusula.app.data.*

internal fun LazyListScope.cartItems(products: List<Product>, cart: Map<String, Int>, confirmed: Boolean, busy: Boolean, error: String?,
    onQuantity: (Product, Int) -> Unit, onCheckout: () -> Unit, onStore: () -> Unit) {
                        item { Heading("Sepetin", "Kamp hazırlığını tamamla.") }
                        if (cart.isEmpty()) item { InfoCard("Sepetin henüz boş", "Mağazadan bir ürün seçip sepete ekleyebilirsin."); Button(onClick = { onStore() }) { Text("Mağazaya git") } }
                        items(products.filter { cart.containsKey(it.id) }, key = { it.id }) { product ->
                            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                                Text(product.name, fontWeight = FontWeight.Bold)
                                Text(money(product.priceKurus * (cart[product.id] ?: 0)))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { onQuantity(product, (cart[product.id] ?: 0) - 1) }) { Text("−") }
                                    AnimatedContent(targetState = cart[product.id] ?: 0, label = "Sepet adedi") { count -> Text("$count") }
                                    TextButton(onClick = { onQuantity(product, (cart[product.id] ?: 0) + 1) }, enabled = (cart[product.id] ?: 0) < product.stock) { Text("+") }
                                    Spacer(Modifier.weight(1f)); TextButton(onClick = { onQuantity(product, 0) }) { Text("Kaldır") }
                                }
                            } }
                        }
                        if (cart.isNotEmpty()) {
                            item { Text("Toplam: ${money(cartTotal(cart, products))}", style = MaterialTheme.typography.titleLarge) }
                            item {
                                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                Button(onClick = { onCheckout() }, enabled = !busy && confirmed, modifier = Modifier.fillMaxWidth()) { Text("Siparişi tamamla") }
                                Text("Stok ve fiyat onay sırasında tekrar kontrol edilir.", style = MaterialTheme.typography.bodySmall)
                            }
                        }

}
internal fun LazyListScope.profileItems(favoritesCount: Int, cartCount: Int, dark: Boolean,
    onDarkChange: (Boolean) -> Unit, onOrders: () -> Unit, onFavorites: () -> Unit, accountPanel: @Composable () -> Unit) {
                        item { Heading("Profilim", "Hesabın, siparişlerin ve tercihlerin.") }
                        item { accountPanel() }
                        item {
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Kamp hazırlığım", style = MaterialTheme.typography.titleMedium)
                                    Text("${favoritesCount} favori kayıt · ${cartCount} ürün sepette")
                                    Button(onClick = { onOrders() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Siparişlerim →") }
                                    OutlinedButton(onClick = { onFavorites() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Favorilerim →") }
                                }
                            }
                        }
                        item {
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(18.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) { Text("Görünüm", style = MaterialTheme.typography.titleMedium); Text("Koyu tema", style = MaterialTheme.typography.bodyMedium) }
                                    Switch(checked = dark, onCheckedChange = { onDarkChange(it) })
                                }
                            }
                        }

}
