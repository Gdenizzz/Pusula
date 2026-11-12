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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pusula.app.data.*
import com.pusula.app.auth.AuthController
import com.pusula.app.auth.AuthPanel
import com.pusula.app.admin.*
import com.pusula.app.auth.AccountAccessPanel

class MainActivity : ComponentActivity() {
    companion object {
        private var processSessionStarted = false
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Require an explicit login on a new launch, but preserve the current session
        // through screen rotation and other in-process configuration recreation.
        if (!processSessionStarted || savedInstanceState == null) {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
        }
        processSessionStarted = true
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
    var authMode by remember { mutableStateOf("login") }
    var showOrders by rememberSaveable { mutableStateOf(false) }
    var checkout by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    BackHandler(enabled = authMode != "login" && authController.account?.emailVerified != true) { authMode = "login"; authController.clearMessage() }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selectedProduct by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCamp by rememberSaveable { mutableStateOf<String?>(null) }
    var category by rememberSaveable { mutableStateOf("Tümü") }
    var query by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val preferences = remember(context, authController.account?.uid) { LocalPreferences(context, authController.account?.uid) }
    val catalog = remember { ProductCatalog() }
    val orders = remember { Orders() }
    DisposableEffect(context) {
        val owner = context as? androidx.lifecycle.LifecycleOwner
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) authController.reloadAccount(silent = true)
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    DisposableEffect(authController.account?.uid, authController.canUseApp, catalog.roleConfirmed, catalog.isAdmin) {
        if (authController.canUseApp && catalog.roleConfirmed) authController.account?.uid?.let { orders.start(it, catalog.isAdmin) }
        onDispose { orders.stop() }
    }
    DisposableEffect(authController.account?.uid, authController.canUseApp) {
        if (authController.canUseApp) authController.account?.uid?.let { catalog.start(it) }
        onDispose { catalog.stop() }
    }
    var campsLoading by remember { mutableStateOf(false) }
    var campsError by remember { mutableStateOf<String?>(null) }
    val mapCamps by produceState<List<Campsite>>(emptyList(), authController.canUseApp, catalog.roleConfirmed, catalog.isAdmin) {
        if (authController.canUseApp && catalog.roleConfirmed && !catalog.isAdmin) {
            campsLoading = true; campsError = null
            try { value = MapCampRepository.load(context) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (_: Exception) { campsError = "Kamp kayıtları okunamadı. Uygulamayı yeniden açıp dene." }
            finally { campsLoading = false }
        } else { value = emptyList() }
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
        showOrders = false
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
    BackHandler(enabled = !catalog.isAdmin && (selectedProduct != null || selectedCamp != null || showOrders)) {
        showOrders = false; selectedProduct = null; selectedCamp = null
    }
    LaunchedEffect(authController.account?.uid) {
        favoritesOnly = false
        campQuery = ""
        checkout = false
        showOrders = false
        tab = 0
        selectedProduct = null
        selectedCamp = null
    }
    PusulaTheme(dark = dark) {
        if (authController.account == null || !authController.canUseApp) {
            Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
                topBar = { CenterAlignedTopAppBar(title = { PusulaBrand() }, navigationIcon = { if (authMode != "login") NavigationArrow { authMode = "login"; authController.clearMessage() } }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (authController.account?.emailVerified == true) {
                        item { AccountAccessPanel(authController) }
                    } else {
                        if (authMode != "reset") item { OutdoorHero("Maceran burada başlıyor.", "Kamp ekipmanlarını ve kamp alanlarını keşfetmek için giriş yap veya hesap oluştur.") }
                        item { AuthPanel(authController, authMode) { authMode = it } }
                    }
                }
            }
            return@PusulaTheme
        }
        if (!catalog.roleConfirmed) {
            Scaffold(containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = MaterialTheme.colorScheme.onBackground,
                topBar = { CenterAlignedTopAppBar(title = { PusulaBrand() }) }) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Heading("Hesabın hazırlanıyor", catalog.roleError ?: "Hesap yetkisi doğrulanıyor…")
                    if (catalog.roleError == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                    OutlinedButton(onClick = { authController.account?.uid?.let { catalog.start(it) } }) { Text("Yeniden dene") }
                    TextButton(onClick = authController::signOut) { Text("Çıkış yap") }
                }
            }
            return@PusulaTheme
        }
        if (catalog.isAdmin) {
            AdminWorkspace(authController, catalog, orders, dark) { dark = it; preferences.saveDarkTheme(it) }
            return@PusulaTheme
        }
        if (checkout) AlertDialog(onDismissRequest = { if (!orders.busy) checkout = false },
            title = { Text("Kamp çantan hazır mı?") }, text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { Text("Toplam ${money(cartTotal(cart, catalog.products))}. Sipariş admin onayına gönderilecek. Bu aşamada ödeme alınmaz."); orders.error?.let { Text(it, color = MaterialTheme.colorScheme.error) } } },
            confirmButton = { Button(enabled = !orders.busy, onClick = { orders.create(cart.toMap(), catalog.products, authController.account?.name.orEmpty()) { cart.clear(); preferences.saveCart(emptyMap()); checkout = false; showOrders = true } }) { Text(if (orders.busy) "Gönderiliyor…" else "Sipariş oluştur") } },
            dismissButton = { TextButton(enabled = !orders.busy, onClick = { checkout = false }) { Text("Sepete dön") } })
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = { CenterAlignedTopAppBar(
                title = { TextButton(onClick = { goHome() }) { PusulaBrand() } },
                navigationIcon = {
                    if (showOrders || selectedProduct != null || selectedCamp != null) NavigationArrow {
                        when {
                            showOrders -> { showOrders = false; tab = 4 }
                            selectedProduct != null -> { selectedProduct = null; tab = 0 }
                            else -> selectedCamp = null
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) },
            bottomBar = {
                PusulaNavigationBar(tab) { index ->
                    showOrders = false; tab = index
                    selectedProduct = null; selectedCamp = null
                }
            }
        ) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { Text(when { showOrders -> "Siparişlerim"; tab == 1 -> "Kamp rotaları"; tab == 2 -> "Favori kamp alanlarım"; tab == 3 -> "Kamp hazırlığım"; tab == 4 -> "Hesabım"; catalog.confirmed -> "Mağaza • Güncel ürünler"; else -> "Mağaza • Veriler yükleniyor" }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
                if (catalog.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                catalog.error?.let { error -> item {
                    InfoCard("Mağazaya bağlanılamadı", error)
                    TextButton(onClick = { authController.account?.uid?.let { catalog.start(it) } }) { Text("Yeniden dene") }
                } }
                when {
                    showOrders -> {
                        item { OrderPanel(orders, authController.account!!.uid, false) }
                    }
                    selectedProduct != null -> {
                        val product = catalog.products.firstOrNull { it.id == selectedProduct }
                        if (product == null) {
                            item { InfoCard("Ürün artık gösterilemiyor", "Ürün satıştan kaldırılmış olabilir. Mağazaya dönerek güncel ürünleri inceleyebilirsin.") }
                        } else {
                        productDetailItems(product, cart[product.id] ?: 0) { changeQuantity(product, (cart[product.id] ?: 0) + 1) }
                        }
                    }
                    selectedCamp != null -> {
                        val camp = mapCamps.firstOrNull { it.id == selectedCamp } ?: DemoCatalog.campsites.firstOrNull { it.name == selectedCamp }
                        if (camp == null) { item { InfoCard("Yer bulunamadı", "Keşfet ekranından yeni bir yer seçebilirsin.") } } else {
                        campDetailItems(camp, isFavorite(camp)) { toggleFavorite(camp) }
                        }
                    }
                    tab == 0 -> {
                        storeItems(catalog.products, catalog.loading, catalog.error, query, category,
                            onQueryChange = { query = it }, onCategoryChange = { category = it },
                            onSelectProduct = { selectedProduct = it })
                    }
                    tab == 1 -> {
                        item(key = "turkey-camp-map") {
                            if (mapCamps.isNotEmpty()) TurkeyCampMap(mapCamps) { id -> selectedCamp = id }
                            else if (campsError != null) InfoCard("Harita hazırlanamadı", campsError.orEmpty())
                            else { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Kamp haritası hazırlanıyor…") }
                        }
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
                        favoriteCampItems(DemoCatalog.campsites + mapCamps, favorites, campsLoading,
                            onSelect = { selectedCamp = it }, onToggle = { toggleFavorite(it) }, onExplore = { tab = 1 })
                        campsError?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
                    }
                    tab == 3 -> {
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
                        item { AuthPanel(authController, authMode, isAdmin = false) { authMode = it } }
                        item {
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Kamp hazırlığım", style = MaterialTheme.typography.titleMedium)
                                    Text("${favorites.size} favori kamp alanı · ${cart.values.sum()} ürün sepette")
                                    Button(onClick = { showOrders = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Siparişlerim →") }
                                    OutlinedButton(onClick = { tab = 2 }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Favori kamp alanlarım →") }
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

                    }
                }
            }
        }
    }
}

@Composable internal fun Heading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold); Text(subtitle, style = MaterialTheme.typography.bodyLarge) }
}
@Composable private fun SymbolPanel(symbol: String) {
    Box(Modifier.fillMaxWidth().height(170.dp).background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.primaryContainer)), RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) { Text(symbol, fontSize = 70.sp) }
}
@Composable private fun InfoCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(body) } }
}

@Composable private fun StoreProductCard(product: Product, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.heightIn(min = 360.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .7f)), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProductPhoto(product.imageUrls.firstOrNull(), product.symbol, product.name, Modifier.fillMaxWidth().height(112.dp), productId = product.id)
            Text(product.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, minLines = 2, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(money(product.priceKurus), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(if (product.stock == 0) "Stok tükendi" else "Stok: ${product.stock}", style = MaterialTheme.typography.labelSmall)
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text("İncele  →", Modifier.padding(horizontal = 12.dp, vertical = 9.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

internal fun androidx.compose.foundation.lazy.LazyListScope.storeItems(
    products: List<Product>, loading: Boolean, error: String?, query: String, category: String,
    onQueryChange: (String) -> Unit, onCategoryChange: (String) -> Unit,
    onSelectProduct: (String) -> Unit
) {
    item { OutdoorHero("Doğaya hazır ol.", "Bir sonraki maceran için kamp ekipmanlarını keşfet.") }
    item { OutlinedTextField(value = query, onValueChange = { onQueryChange(it) }, label = { Text("Ürün ara") }, singleLine = true, shape = RoundedCornerShape(18.dp), colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) }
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
