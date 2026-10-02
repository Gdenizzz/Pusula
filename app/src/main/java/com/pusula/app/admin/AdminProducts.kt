package com.pusula.app.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pusula.app.data.*
import com.pusula.app.ProductPhoto

@Composable
fun AdminProducts(catalog: ProductCatalog, editorOpen: Boolean, onEditorChange: (Boolean) -> Unit) {
    var editing by remember { mutableStateOf<Product?>(null) }
    var deleting by remember { mutableStateOf<Product?>(null) }
    var search by rememberSaveable { mutableStateOf("") }
    BackHandler(enabled = editorOpen && !catalog.writing) {
        catalog.clearWriteMessage(); onEditorChange(false); editing = null
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Ürün yönetimi", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Satıştaki ve satıştan kaldırılan tüm ürünleri yönet.")
        catalog.adminError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (catalog.adminLoading || catalog.writing) LinearProgressIndicator(Modifier.fillMaxWidth())
        catalog.writeMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        if (editorOpen) {
            key(editing?.id) {
                ProductEditor(editing, catalog, onDone = { onEditorChange(false); editing = null })
            }
        } else {
            Button(onClick = { catalog.clearWriteMessage(); editing = null; onEditorChange(true) }, enabled = !catalog.writing && !catalog.seeding) { Text("+ Yeni ürün ekle") }
            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Ürün ara") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            val products = catalog.allProducts.filter { it.name.contains(search, ignoreCase = true) }
            if (products.isEmpty() && !catalog.adminLoading && catalog.adminError == null) Text("Gösterilecek ürün bulunamadı.")
            products.forEach { product ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(product.name, style = MaterialTheme.typography.titleMedium)
                        Text("${money(product.priceKurus)} · Stok: ${product.stock}")
                        Text(if (product.isOnSale) "Satışta" else "Satışa kapalı", color = MaterialTheme.colorScheme.primary)
                        if (product.stock == 0) Text("Stok tükendi", color = MaterialTheme.colorScheme.error)
                        Row(Modifier.horizontalScroll(rememberScrollState())) {
                            TextButton(onClick = { catalog.clearWriteMessage(); editing = product; onEditorChange(true) }, enabled = !catalog.writing && !catalog.seeding) { Text("Düzenle") }
                            TextButton(onClick = { catalog.setOnSale(product) }, enabled = !catalog.writing && !catalog.seeding) { Text(if (product.isOnSale) "Satıştan kaldır" else "Satışa aç") }
                            TextButton(onClick = { catalog.clearWriteMessage(); deleting = product }, enabled = !catalog.writing && !catalog.seeding) { Text("Sil", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }
    deleting?.let { product ->
        AlertDialog(
            onDismissRequest = { if (!catalog.writing) deleting = null },
            title = { Text("Ürün silinsin mi?") },
            text = { Column { Text("${product.name} kalıcı olarak silinecek. Bu işlem geri alınamaz."); catalog.writeMessage?.let { Text(it) } } },
            confirmButton = { TextButton(onClick = { catalog.deleteProduct(product) { deleting = null } }, enabled = !catalog.writing) { Text("Ürünü sil", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleting = null }, enabled = !catalog.writing) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun ProductEditor(product: Product?, catalog: ProductCatalog, onDone: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(product?.name.orEmpty()) }
    var category by rememberSaveable { mutableStateOf(product?.category ?: "Ekipman") }
    var description by rememberSaveable { mutableStateOf(product?.description.orEmpty()) }
    var price by rememberSaveable { mutableStateOf(product?.let { java.math.BigDecimal(it.priceKurus).movePointLeft(2).toPlainString().replace('.', ',') }.orEmpty()) }
    var stock by rememberSaveable { mutableStateOf(product?.stock?.toString() ?: "0") }
    var imageUrl by rememberSaveable { mutableStateOf(product?.imageUrls?.firstOrNull().orEmpty()) }
    var preview by remember { mutableStateOf(product?.imageUrls?.firstOrNull().orEmpty()) }
    var previewError by remember { mutableStateOf(false) }
    var onSale by rememberSaveable { mutableStateOf(product?.isOnSale ?: true) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (product == null) "Yeni ürün" else "Ürünü düzenle", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ürün adı") }, enabled = !catalog.writing, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Barınma", "Mutfak", "Ekipman").forEach { value -> FilterChip(selected = category == value, onClick = { category = value }, label = { Text(value) }, enabled = !catalog.writing) }
            }
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Açıklama") }, enabled = !catalog.writing, minLines = 3, modifier = Modifier.fillMaxWidth())
            Text("Ürün fotoğrafı", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it; previewError = false }, label = { Text("Fotoğraf bağlantısı (isteğe bağlı)") }, supportingText = { Text("Doğrudan HTTPS fotoğraf bağlantısı. Boş bırakırsan fotoğraf kaldırılır.") }, isError = previewError, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), enabled = !catalog.writing, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = { previewError = imageUrl.isNotBlank() && photoUrl(imageUrl) == null; if (!previewError) preview = imageUrl.trim() }, enabled = !catalog.writing, modifier = Modifier.fillMaxWidth()) { Text("Fotoğrafı önizle") }
            if (preview.isNotBlank()) ProductPhoto(preview, product?.symbol ?: "⛺", name, Modifier.fillMaxWidth().height(200.dp), detailed = true)
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Fiyat (TL)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), enabled = !catalog.writing, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stok adedi") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !catalog.writing, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row { Text("Satışa açık", modifier = Modifier.weight(1f)); Switch(checked = onSale, onCheckedChange = { onSale = it }, enabled = !catalog.writing) }
            Button(onClick = { catalog.saveProduct(product, name, category, description, price, stock, onSale, imageUrl, onDone) }, enabled = !catalog.writing && !catalog.seeding, modifier = Modifier.fillMaxWidth()) { Text(if (catalog.writing) "Kaydediliyor…" else "Kaydet") }
            TextButton(onClick = { catalog.clearWriteMessage(); onDone() }, enabled = !catalog.writing) { Text("Vazgeç") }
        }
    }
}
