package com.pusula.app

import android.os.Bundle
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedContent
import kotlinx.coroutines.launch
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
    var adminEditor by remember { mutableStateOf(false) }
    var authMode by remember { mutableStateOf("login") }
    var adminExpanded by remember { mutableStateOf(false) }
    var seedConfirmation by remember { mutableStateOf(false) }
    var showOrders by rememberSaveable { mutableStateOf(false) }
    var adminOrders by rememberSaveable { mutableStateOf(false) }
    var checkout by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAdmin by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showAdmin) { if (!showAdmin) adminEditor = false }
    BackHandler(enabled = authMode != "login" && authController.account?.emailVerified != true) { authMode = "login"; authController.clearMessage() }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selectedProduct by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCamp by rememberSaveable { mutableStateOf<String?>(null) }
    var category by rememberSaveable { mutableStateOf("Tümü") }
    var query by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val mapCamps = remember(context) { readMapCamps(context) }
    val preferences = remember(context, authController.account?.uid) { LocalPreferences(context, authController.account?.uid) }
    val catalog = remember { ProductCatalog() }
    val orders = remember { Orders() }
    DisposableEffect(authController.account?.uid, authController.account?.emailVerified, catalog.isAdmin) {
        if (authController.account?.emailVerified == true) authController.account?.uid?.let { orders.start(it, catalog.isAdmin) }
        onDispose { orders.stop() }
    }
    DisposableEffect(authController.account?.uid, authController.account?.emailVerified) {
        if (authController.account?.emailVerified == true) authController.account?.uid?.let { catalog.start(it) }
        onDispose { catalog.stop() }
    }
    LaunchedEffect(catalog.isAdmin) {
        val setup = context.getSharedPreferences("pusula_catalog_setup", android.content.Context.MODE_PRIVATE)
        if (catalog.isAdmin && !setup.getBoolean("expanded_v1", false)) {
            catalog.seedProducts(DemoCatalog.products.drop(10)) { setup.edit().putBoolean("expanded_v1", true).apply() }
        }
    }
    var dark by remember { mutableStateOf(preferences.loadDarkTheme()) }
    val cart = remember(preferences) { mutableStateMapOf<String, Int>().apply { putAll(preferences.loadCart()) } }
    var favorites by remember(preferences) { mutableStateOf(preferences.loadFavorites()) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var campCategory by rememberSaveable { mutableStateOf("Tümü") }
    var campQuery by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(catalog.products, catalog.confirmed, preferences) {
        if (catalog.confirmed && catalog.error == null) {
            val valid = sanitizeCart(cart.toMap(), catalog.products)
            if (valid != cart.toMap()) { cart.clear(); cart.putAll(valid); preferences.saveCart(valid) }
        }
    }
    fun goHome() {
        showAdmin = false; showOrders = false; adminOrders = false
        selectedProduct = null; selectedCamp = null; tab = 0
        category = "Tümü"; query = ""
    }
    fun changeQuantity(product: Product, quantity: Int) {
        val count = quantity.coerceIn(0, product.stock)
        if (count == 0) cart.remove(product.id) else cart[product.id] = count
        preferences.saveCart(cart.toMap())
        if (count > 0 && quantity > 0) scope.launch { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar("${product.name} · Sepette $count adet") }
    }
    fun isFavorite(camp: Campsite) = camp.id in favorites || camp.name in favorites
    fun toggleFavorite(camp: Campsite) {
        favorites = if (isFavorite(camp)) favorites - camp.id - camp.name else favorites + camp.id
        preferences.saveFavorites(favorites)
    }
    BackHandler(enabled = selectedProduct != null || selectedCamp != null || showAdmin || showOrders) {
        showAdmin = false
        showOrders = false
        adminOrders = false
        selectedProduct = null
        selectedCamp = null
    }
    val palette = if (dark) darkColorScheme(primary = Color(0xFFA8D5B5)) else lightColorScheme(
        primary = Color(0xFF285C45), background = Color(0xFFF6F7F2), surface = Color(0xFFF6F7F2),
        secondaryContainer = Color(0xFFE1EBDC)
    )
    LaunchedEffect(authController.account?.uid) {
        favoritesOnly = false
        campQuery = ""
        checkout = false
        adminExpanded = false; seedConfirmation = false
        showAdmin = false
        showOrders = false
        adminOrders = false
        tab = 0
        selectedProduct = null
        selectedCamp = null
    }
    MaterialTheme(colorScheme = palette, typography = Typography(
        bodyLarge = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, lineHeight = 27.sp),
        bodyMedium = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
        bodySmall = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
        labelLarge = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        labelMedium = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        labelSmall = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
        titleSmall = androidx.compose.ui.text.TextStyle(fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold)
    )) {
        if (authController.account == null || authController.account?.emailVerified != true) {
            Scaffold(
                topBar = { CenterAlignedTopAppBar(title = { Text("✥  Pusula", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }, navigationIcon = { if (authMode != "login") NavigationArrow { authMode = "login"; authController.clearMessage() } }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item { Heading("Maceran burada başlıyor.", "Kamp ekipmanlarını ve kamp alanlarını keşfetmek için giriş yap veya hesap oluştur.") }
                    item { AuthPanel(authController, authMode) { authMode = it } }
                }
            }
            return@MaterialTheme
        }
        if (seedConfirmation) AlertDialog(onDismissRequest = { seedConfirmation = false }, title = { Text("Örnek ürünleri ekle") }, text = { Text("20 örnek ürünün eksik olanları veritabanına eklenecek. Mevcut ürünler değiştirilmeyecek.") }, confirmButton = { TextButton(onClick = { seedConfirmation = false; catalog.seedProducts() }) { Text("Örnek ürünleri ekle") } }, dismissButton = { OutlinedButton(onClick = { seedConfirmation = false }) { Text("Vazgeç") } })
        if (checkout) AlertDialog(onDismissRequest = { if (!orders.busy) checkout = false },
            title = { Text("Kamp çantan hazır mı?") }, text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { Text("Toplam ${money(cartTotal(cart, catalog.products))}. Sipariş admin onayına gönderilecek. Bu aşamada ödeme alınmaz."); orders.error?.let { Text(it, color = MaterialTheme.colorScheme.error) } } },
            confirmButton = { Button(enabled = !orders.busy, onClick = { orders.create(cart.toMap(), catalog.products, authController.account?.name.orEmpty()) { cart.clear(); preferences.saveCart(emptyMap()); checkout = false; showOrders = true; adminOrders = false } }) { Text(if (orders.busy) "Gönderiliyor…" else "Sipariş oluştur") } },
            dismissButton = { TextButton(enabled = !orders.busy, onClick = { checkout = false }) { Text("Sepete dön") } })
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = { CenterAlignedTopAppBar(
                title = { TextButton(onClick = { goHome() }) { Text("✥  Pusula", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) } },
                navigationIcon = {
                    if (showAdmin || showOrders || selectedProduct != null || selectedCamp != null) NavigationArrow {
                        when {
                            showAdmin && adminEditor -> { adminEditor = false; catalog.clearWriteMessage() }
                            showAdmin -> { showAdmin = false; tab = 3 }
                            showOrders -> { showOrders = false; tab = 3 }
                            selectedProduct != null -> { selectedProduct = null; tab = 0 }
                            else -> { selectedCamp = null; tab = 1 }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) },
            bottomBar = {
                NavigationBar {
                    listOf("Mağaza" to "⛺", "Keşfet" to "⌖", "Sepet" to "▤", "Profil" to "◉").forEachIndexed { index, item ->
                        NavigationBarItem(selected = tab == index, onClick = { showAdmin = false; showOrders = false; tab = index; selectedProduct = null; selectedCamp = null },
                            icon = { Text(item.second, fontSize = 26.sp) }, label = { Text(item.first) })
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
                    showOrders -> {
                        item { OrderPanel(orders, authController.account!!.uid, adminOrders && catalog.isAdmin) }
                    }
                    showAdmin && catalog.isAdmin -> {
                        item { AdminProducts(catalog, adminEditor) { adminEditor = it } }
                    }
                    selectedProduct != null -> {
                        val product = catalog.products.firstOrNull { it.id == selectedProduct }
                        if (product == null) {
                            item { InfoCard("Ürün artık gösterilemiyor", "Ürün satıştan kaldırılmış olabilir. Mağazaya dönerek güncel ürünleri inceleyebilirsin.") }
                        } else {
                        item { ProductPhoto(product.imageUrls.firstOrNull(), product.symbol, product.name, Modifier.fillMaxWidth().height(230.dp), detailed = true) }
                        item { Heading(product.name, product.description) }
                        item { Text("${money(product.priceKurus)} · Stok: ${product.stock}", style = MaterialTheme.typography.titleLarge) }
                        item { Button(onClick = { changeQuantity(product, (cart[product.id] ?: 0) + 1) }, enabled = (cart[product.id] ?: 0) < product.stock, modifier = Modifier.fillMaxWidth()) {
                            Text(if ((cart[product.id] ?: 0) >= product.stock) "Stok sınırına ulaşıldı" else "Sepete ekle")
                        } }
                        }
                    }
                    selectedCamp != null -> {
                        val camp = mapCamps.firstOrNull { it.id == selectedCamp } ?: DemoCatalog.campsites.firstOrNull { it.name == selectedCamp }
                        if (camp == null) { item { InfoCard("Yer bulunamadı", "Keşfet ekranından yeni bir yer seçebilirsin.") } } else {
                        item { CampGallery(camp.name) }
                        item { Heading(camp.name, "${camp.city} · ${camp.description}") }
                        item { Text(camp.facilities) }
                        item { val routeLinks = androidx.compose.ui.platform.LocalUriHandler.current
                            Button(onClick = { routeLinks.openUri(campDirectionsUrl(camp)) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Google Haritalar'da yol tarifi") }
                        }
                        item { OutlinedButton(onClick = { toggleFavorite(camp) }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (isFavorite(camp)) "♥ Favorilerden çıkar" else "♡ Favorilere ekle")
                        } }
                        item { InfoCard("Pusula seçkisi", camp.recommendation) }
                        item { InfoCard("Hava durumu", "Hava durumu servisi henüz bağlı değil. Gerçek tahmin bilgisi burada gösterilecek.") }
                        }
                    }
                    tab == 0 -> {
                        item { Heading("Doğaya hazır ol.", "Bir sonraki maceran için kamp ekipmanlarını keşfet.") }
                        item { OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Ürün ara") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                        item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Tümü", "Barınma", "Mutfak", "Ekipman").forEach { name -> FilterChip(selected = category == name, onClick = { category = name }, label = { Text(name) }) }
                        } }
                        val filtered = catalog.products.filter { (category == "Tümü" || it.category == category) && it.name.contains(query, ignoreCase = true) }
                        if (filtered.isEmpty() && !catalog.loading && catalog.error == null) item { Text(if (catalog.products.isEmpty()) "Mağazada henüz satışa açık ürün yok." else "Aramana uygun ürün bulunamadı.") }
                        items(filtered.chunked(2), key = { row -> row.first().id }) { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { product ->
                                    StoreProductCard(product, Modifier.weight(1f)) { selectedProduct = product.id }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    tab == 1 -> {
                        item(key = "turkey-camp-map") { TurkeyCampMap { id -> selectedCamp = id } }
                        item { Heading("Pusula önerileri", "Resmî kaynaklardan seçtiğimiz 12 yer. Tüm harita kayıtları yukarıda.") }
                        item { OutlinedTextField(value = campQuery, onValueChange = { campQuery = it }, label = { Text("Kamp alanı veya şehir ara") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                        item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Tümü", "Deniz", "Göl", "Orman", "Doğa", "Tesis").forEach { value -> FilterChip(selected = campCategory == value, onClick = { campCategory = value }, label = { Text(value) }) }
                        } }
                        item { FilterChip(selected = favoritesOnly, onClick = { favoritesOnly = !favoritesOnly }, label = { Text("♥ Yalnızca favorilerim (${favorites.size})") }) }
                        val campCandidates = if (favoritesOnly) (DemoCatalog.campsites + mapCamps).distinctBy { it.id } else DemoCatalog.campsites
                        val camps = campCandidates.filter { camp ->
                            (campCategory == "Tümü" || camp.category.contains(campCategory)) &&
                            (!favoritesOnly || isFavorite(camp)) &&
                            (camp.name.contains(campQuery, ignoreCase = true) || camp.city.contains(campQuery, ignoreCase = true))
                        }
                        if (camps.isEmpty()) item { InfoCard("Kamp alanı bulunamadı", "Arama ve filtreleri değiştirebilir veya bir kamp alanını favorilerine ekleyebilirsin.") }
                        items(camps, key = { it.id }) { camp ->
                            Card(Modifier.fillMaxWidth().animateContentSize().clickable { selectedCamp = camp.id }) { Column(Modifier.padding(20.dp)) {
                                Text("${camp.city} · ${camp.category}", color = MaterialTheme.colorScheme.primary); Text(camp.name, style = MaterialTheme.typography.titleLarge); Text(camp.description); Text(camp.recommendation, style = MaterialTheme.typography.bodySmall); Text("Harita ve detay →", modifier = Modifier.padding(top = 12.dp)); TextButton(onClick = { toggleFavorite(camp) }) { Text(if (isFavorite(camp)) "♥ Favoride" else "♡ Favoriye ekle") }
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
                                    AnimatedContent(targetState = cart[product.id] ?: 0, label = "Sepet adedi") { count -> Text("$count") }
                                    TextButton(onClick = { changeQuantity(product, (cart[product.id] ?: 0) + 1) }, enabled = (cart[product.id] ?: 0) < product.stock) { Text("+") }
                                    Spacer(Modifier.weight(1f)); TextButton(onClick = { changeQuantity(product, 0) }) { Text("Kaldır") }
                                }
                            } }
                        }
                        if (cart.isNotEmpty()) {
                            item { Text("Toplam: ${money(cartTotal(cart, catalog.products))}", style = MaterialTheme.typography.titleLarge) }
                            item {
                                orders.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                Button(onClick = { checkout = true }, enabled = !orders.busy && catalog.confirmed, modifier = Modifier.fillMaxWidth()) { Text("Siparişi tamamla") }
                                Text("Stok ve fiyat onay sırasında tekrar kontrol edilir.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    else -> {
                        item { Heading("Profilim", "Hesabın, siparişlerin ve tercihlerin.") }
                        item { AuthPanel(authController, authMode) { authMode = it } }
                        item {
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Kamp hazırlığım", style = MaterialTheme.typography.titleMedium)
                                    Text("${favorites.size} favori kamp alanı · ${cart.values.sum()} ürün sepette")
                                    Button(onClick = { showOrders = true; adminOrders = false }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Siparişlerim →") }
                                    OutlinedButton(onClick = { favoritesOnly = true; campQuery = ""; campCategory = "Tümü"; tab = 1 }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Favori kamp alanlarım →") }
                                }
                            }
                        }
                        item {
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(18.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) { Text("Görünüm", style = MaterialTheme.typography.titleMedium); Text("Koyu tema", style = MaterialTheme.typography.bodyMedium) }
                                    Switch(checked = dark, onCheckedChange = { dark = it; preferences.saveDarkTheme(it) })
                                }
                            }
                        }
                        if (catalog.isAdmin) item {
                            Card(Modifier.fillMaxWidth().animateContentSize()) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedButton(onClick = { adminExpanded = !adminExpanded }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(if (adminExpanded) "Yönetici araçlarını kapat ↑" else "Yönetici araçları ↓") }
                                    if (adminExpanded) {
                                        Text("Yönetici işlemleri", style = MaterialTheme.typography.titleMedium)
                                        Button(onClick = { showOrders = true; adminOrders = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Sipariş yönetimi →") }
                                        OutlinedButton(onClick = { showAdmin = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Ürün yönetimi →") }
                                        HorizontalDivider()
                                        TextButton(onClick = { seedConfirmation = true }, enabled = !catalog.seeding, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (catalog.seeding) "Örnek veriler ekleniyor…" else "Örnek veri araçları…") }
                                        catalog.seedMessage?.let { Text(it) }
                                    }
                                }
                            }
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
    Box(Modifier.fillMaxWidth().height(170.dp).background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.primaryContainer)), RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) { Text(symbol, fontSize = 70.sp) }
}
@Composable private fun InfoCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(body) } }
}

@Composable private fun StoreProductCard(product: Product, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(310.dp), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProductPhoto(product.imageUrls.firstOrNull(), product.symbol, product.name, Modifier.fillMaxWidth().height(86.dp))
            Text(product.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, minLines = 2, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(money(product.priceKurus), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Spacer(Modifier.weight(1f))
            Text(if (product.stock == 0) "Stok tükendi" else "Stok: ${product.stock}", style = MaterialTheme.typography.labelSmall)
            Text("İncele →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}
