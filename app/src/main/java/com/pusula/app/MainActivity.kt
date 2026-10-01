package com.pusula.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pusula.app.data.*
import com.pusula.app.auth.AuthController
import com.pusula.app.auth.AuthPanel
import com.pusula.app.admin.AdminProducts

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PusulaApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PusulaApp() {
    val authController = remember { AuthController() }
    DisposableEffect(authController) {
        authController.start()
        onDispose { authController.stop() }
    }
    var showAdmin by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selectedProduct by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCamp by rememberSaveable { mutableStateOf<String?>(null) }
    var category by rememberSaveable { mutableStateOf("Tümü") }
    var query by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val preferences = remember(context, authController.account?.uid) { LocalPreferences(context, authController.account?.uid) }
    val catalog = remember { ProductCatalog() }
    DisposableEffect(authController.account?.uid, authController.account?.emailVerified) {
        if (authController.account?.emailVerified == true) authController.account?.uid?.let { catalog.start(it) }
        onDispose { catalog.stop() }
    }
    var dark by remember { mutableStateOf(preferences.loadDarkTheme()) }
    val cart = remember(preferences) { mutableStateMapOf<String, Int>().apply { putAll(preferences.loadCart()) } }
    var favorites by remember(preferences) { mutableStateOf(preferences.loadFavorites()) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var campCity by rememberSaveable { mutableStateOf("Tümü") }
    var campQuery by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(catalog.products, catalog.confirmed, preferences) {
        if (catalog.confirmed && catalog.error == null) {
            val valid = sanitizeCart(cart.toMap(), catalog.products)
            if (valid != cart.toMap()) { cart.clear(); cart.putAll(valid); preferences.saveCart(valid) }
        }
    }
    fun changeQuantity(product: Product, quantity: Int) {
        val count = quantity.coerceIn(0, product.stock)
        if (count == 0) cart.remove(product.id) else cart[product.id] = count
        preferences.saveCart(cart.toMap())
    }
    fun toggleFavorite(name: String) {
        favorites = if (name in favorites) favorites - name else favorites + name
        preferences.saveFavorites(favorites)
    }
    BackHandler(enabled = selectedProduct != null || selectedCamp != null || showAdmin) {
        showAdmin = false
        selectedProduct = null
        selectedCamp = null
    }
    val palette = if (dark) darkColorScheme(primary = Color(0xFFA8D5B5)) else lightColorScheme(
        primary = Color(0xFF285C45), background = Color(0xFFF6F7F2), surface = Color(0xFFF6F7F2),
        secondaryContainer = Color(0xFFE1EBDC)
    )
    LaunchedEffect(authController.account?.uid) {
        showAdmin = false
        tab = 0
        selectedProduct = null
        selectedCamp = null
    }
    MaterialTheme(colorScheme = palette) {
        if (authController.account == null || authController.account?.emailVerified != true) {
            Scaffold(
                topBar = { TopAppBar(title = { Text("✥  Pusula", fontWeight = FontWeight.Bold) }) }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item { Heading("Maceran burada başlıyor.", "Kamp ekipmanlarını ve kamp alanlarını keşfetmek için giriş yap veya hesap oluştur.") }
                    item { AuthPanel(authController) }
                }
            }
            return@MaterialTheme
        }
        Scaffold(
            topBar = { TopAppBar(title = { Text("✥  Pusula", fontWeight = FontWeight.Bold) }, actions = {
                TextButton(onClick = { showAdmin = false; tab = 2; selectedProduct = null; selectedCamp = null }) { Text("Sepet (${cart.values.sum()})") }
            }) },
            bottomBar = {
                NavigationBar {
                    listOf("Mağaza" to "⛺", "Keşfet" to "⌖", "Sepet" to "▤", "Profil" to "◉").forEachIndexed { index, item ->
                        NavigationBarItem(selected = tab == index, onClick = { showAdmin = false; tab = index; selectedProduct = null; selectedCamp = null },
                            icon = { Text(item.second, fontSize = 22.sp) }, label = { Text(item.first) })
                    }
                }
            }
        ) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { Text(if (catalog.confirmed) "Mağaza • Güncel ürünler" else "Mağaza • Veriler yükleniyor", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
                if (catalog.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                catalog.error?.let { error -> item {
                    InfoCard("Mağazaya bağlanılamadı", error)
                    TextButton(onClick = { authController.account?.uid?.let { catalog.start(it) } }) { Text("Yeniden dene") }
                } }
                when {
                    showAdmin && catalog.isAdmin -> {
                        item { TextButton(onClick = { showAdmin = false }) { Text("← Profile dön") } }
                        item { AdminProducts(catalog) }
                    }
                    selectedProduct != null -> {
                        val product = catalog.products.firstOrNull { it.id == selectedProduct }
                        item { TextButton(onClick = { selectedProduct = null }) { Text("← Mağazaya dön") } }
                        if (product == null) {
                            item { InfoCard("Ürün artık gösterilemiyor", "Ürün satıştan kaldırılmış olabilir. Mağazaya dönerek güncel ürünleri inceleyebilirsin.") }
                        } else {
                        item { SymbolPanel(product.symbol) }
                        item { Heading(product.name, product.description) }
                        item { Text("${money(product.priceKurus)} · Stok: ${product.stock}", style = MaterialTheme.typography.titleLarge) }
                        item { Button(onClick = { changeQuantity(product, (cart[product.id] ?: 0) + 1) }, enabled = (cart[product.id] ?: 0) < product.stock, modifier = Modifier.fillMaxWidth()) {
                            Text(if ((cart[product.id] ?: 0) >= product.stock) "Stok sınırına ulaşıldı" else "Sepete ekle")
                        } }
                        }
                    }
                    selectedCamp != null -> {
                        val camp = DemoCatalog.campsites.first { it.name == selectedCamp }
                        item { TextButton(onClick = { selectedCamp = null }) { Text("← Kamp alanlarına dön") } }
                        item { SymbolPanel("⌖") }
                        item { Heading(camp.name, "${camp.city} · ${camp.description}") }
                        item { Text(camp.facilities) }
                        item { OutlinedButton(onClick = { toggleFavorite(camp.name) }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (camp.name in favorites) "♥ Favorilerden çıkar" else "♡ Favorilere ekle")
                        } }
                        item { InfoCard("Örnek kamp alanı", "Bu kayıt doğrulanmış bir kamp önerisi değildir. Gerçek alanlar ve kaynak bilgileri sonraki aşamada eklenecek.") }
                        item { InfoCard("Hava durumu", "Hava durumu servisi henüz bağlı değil. Gerçek tahmin bilgisi burada gösterilecek.") }
                    }
                    tab == 0 -> {
                        item { Heading("Doğaya hazır ol.", "Bir sonraki maceran için kamp ekipmanlarını keşfet.") }
                        item { OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Ürün ara") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                        item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Tümü", "Barınma", "Mutfak", "Ekipman").forEach { name -> FilterChip(selected = category == name, onClick = { category = name }, label = { Text(name) }) }
                        } }
                        val filtered = catalog.products.filter { (category == "Tümü" || it.category == category) && it.name.contains(query, ignoreCase = true) }
                        if (filtered.isEmpty() && !catalog.loading && catalog.error == null) item { Text(if (catalog.products.isEmpty()) "Mağazada henüz satışa açık ürün yok." else "Aramana uygun ürün bulunamadı.") }
                        items(filtered, key = { it.id }) { product ->
                            Card(Modifier.fillMaxWidth().clickable { selectedProduct = product.id }) {
                                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(product.symbol, fontSize = 36.sp, modifier = Modifier.width(60.dp))
                                    Column(Modifier.weight(1f)) { Text(product.category, style = MaterialTheme.typography.labelSmall); Text(product.name, fontWeight = FontWeight.SemiBold); Text(money(product.priceKurus), color = MaterialTheme.colorScheme.primary) }
                                    Text("→")
                                }
                            }
                        }
                    }
                    tab == 1 -> {
                        item { Heading("Rotanı keşfet.", "Kamp alanları, olanaklar ve hava tahminleri tek yerde.") }
                        item { OutlinedTextField(value = campQuery, onValueChange = { campQuery = it }, label = { Text("Kamp alanı veya şehir ara") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                        item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (listOf("Tümü") + DemoCatalog.campsites.map { it.city }.distinct()).forEach { city ->
                                FilterChip(selected = campCity == city, onClick = { campCity = city }, label = { Text(city) })
                            }
                        } }
                        item { FilterChip(selected = favoritesOnly, onClick = { favoritesOnly = !favoritesOnly }, label = { Text("♥ Yalnızca favorilerim (${favorites.size})") }) }
                        val camps = DemoCatalog.campsites.filter { camp ->
                            (campCity == "Tümü" || camp.city == campCity) &&
                            (!favoritesOnly || camp.name in favorites) &&
                            (camp.name.contains(campQuery, ignoreCase = true) || camp.city.contains(campQuery, ignoreCase = true))
                        }
                        if (camps.isEmpty()) item { InfoCard("Kamp alanı bulunamadı", "Arama ve filtreleri değiştirebilir veya bir kamp alanını favorilerine ekleyebilirsin.") }
                        items(camps, key = { it.name }) { camp ->
                            Card(Modifier.fillMaxWidth().clickable { selectedCamp = camp.name }) { Column(Modifier.padding(20.dp)) {
                                Text(camp.city, color = MaterialTheme.colorScheme.primary); Text(camp.name, style = MaterialTheme.typography.titleLarge); Text(camp.description); Text("Detayları gör →", modifier = Modifier.padding(top = 12.dp)); TextButton(onClick = { toggleFavorite(camp.name) }) { Text(if (camp.name in favorites) "♥ Favoride" else "♡ Favoriye ekle") }
                            } }
                        }
                    }
                    tab == 2 -> {
                        item { Heading("Sepetin", "Kamp hazırlığını tamamla.") }
                        if (cart.isEmpty()) item { InfoCard("Sepetin henüz boş", "Mağazadan bir ürün seçip sepete ekleyebilirsin."); Button(onClick = { tab = 0 }) { Text("Mağazaya git") } }
                        items(catalog.products.filter { cart.containsKey(it.id) }, key = { it.id }) { product ->
                            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                                Text(product.name, fontWeight = FontWeight.Bold)
                                Text(money(product.priceKurus * (cart[product.id] ?: 0)))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { changeQuantity(product, (cart[product.id] ?: 0) - 1) }) { Text("−") }
                                    Text("${cart[product.id] ?: 0}")
                                    TextButton(onClick = { changeQuantity(product, (cart[product.id] ?: 0) + 1) }, enabled = (cart[product.id] ?: 0) < product.stock) { Text("+") }
                                    Spacer(Modifier.weight(1f)); TextButton(onClick = { changeQuantity(product, 0) }) { Text("Kaldır") }
                                }
                            } }
                        }
                        if (cart.isNotEmpty()) {
                            item { Text("Toplam: ${money(cartTotal(cart, catalog.products))}", style = MaterialTheme.typography.titleLarge) }
                            item { InfoCard("Sipariş bağlantısı hazırlanıyor", "Bu sürümde sipariş oluşturulmaz. Hesap ve veritabanı bağlantısından sonra sipariş verme açılacak.") }
                        }
                    }
                    else -> {
                        item { Heading("Sana özel Pusula", "Görünümünü kendine göre düzenle.") }
                        item { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Koyu tema", modifier = Modifier.weight(1f)); Switch(checked = dark, onCheckedChange = { dark = it; preferences.saveDarkTheme(it) }) } }
                        item { Text("${favorites.size} favori kamp alanı · ${cart.values.sum()} ürün sepette", style = MaterialTheme.typography.bodyLarge) }
                        item { AuthPanel(authController) }
                        if (catalog.isAdmin) item {
                            Button(onClick = { showAdmin = true }, modifier = Modifier.fillMaxWidth()) { Text("Admin · Ürün yönetimi") }
                            InfoCard("Admin başlangıç verileri", "10 örnek ürünü Firestore veritabanına ekleyebilirsin. Var olan kayıtlar değiştirilmez.")
                            Button(onClick = { catalog.seedProducts() }, enabled = !catalog.seeding) { Text(if (catalog.seeding) "Ürünler ekleniyor…" else "Örnek ürünleri ekle") }
                            catalog.seedMessage?.let { Text(it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun Heading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold); Text(subtitle, style = MaterialTheme.typography.bodyLarge) }
}
@Composable private fun SymbolPanel(symbol: String) {
    Box(Modifier.fillMaxWidth().height(170.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) { Text(symbol, fontSize = 70.sp) }
}
@Composable private fun InfoCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(body) } }
}
