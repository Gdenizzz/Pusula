package com.pusula.app

import android.os.Bundle
import com.pusula.app.updates.AppUpdatePrompt
import com.pusula.app.ui.favorites.favoriteCampItems
import com.pusula.app.ui.favorites.favoriteCategories
import com.pusula.app.ui.favorites.favoriteProductItems
import com.pusula.app.ui.weather.LocalWeatherIndicator
import com.pusula.app.ui.store.storeItems
import com.pusula.app.ui.store.productDetailItems
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pusula.app.data.*
import com.pusula.app.auth.AuthPanel
import com.pusula.app.admin.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pusula.app.presentation.CustomerViewModel
import com.pusula.app.presentation.SessionViewModel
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
        val session = ViewModelProvider(this)[SessionViewModel::class.java]
        val customer = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(CustomerViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return CustomerViewModel(LocalUserPreferencesRepository(applicationContext)) as T
            }
        })[CustomerViewModel::class.java]
        setContent { PusulaApp(session, customer) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PusulaApp(session: SessionViewModel, customer: CustomerViewModel) {
    val authController = session.auth
    val customerState by customer.state.collectAsState()
    // Bind before drawing an account's workspace; never render the preceding user's local state.
    val currentUid = authController.account?.uid
    LaunchedEffect(currentUid) { customer.bindAccount(currentUid) }
    val cart = if (customerState.uid == currentUid) customerState.cart else emptyMap()
    val favorites = if (customerState.uid == currentUid) customerState.favorites else emptySet()
    val productFavorites = if (customerState.uid == currentUid) customerState.productFavorites else emptySet()
    var favoriteCategory by rememberSaveable { mutableIntStateOf(0) }
    val dark = customerState.dark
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
    val catalog = session.catalog
    val orders = session.orders
    DisposableEffect(context) {
        val owner = context as? androidx.lifecycle.LifecycleOwner
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) authController.reloadAccount(silent = true)
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    var campAttempt by remember { mutableIntStateOf(0) }
    val campFeed by rememberCampFeed(authController.canUseApp && catalog.roleConfirmed && !catalog.isAdmin, campAttempt)
    val mapCamps = campFeed.camps
    val campsLoading = campFeed.loading
    val campsError = campFeed.error
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var campCategory by rememberSaveable { mutableStateOf("Tümü") }
    var campQuery by rememberSaveable { mutableStateOf("") }
    val catalogForAccount = session.catalogBelongsTo(currentUid)
    LaunchedEffect(catalog.products, catalog.confirmed, catalog.error, customerState.uid, catalogForAccount) {
        customer.reconcileCatalog(catalog.products, catalog.confirmed && catalogForAccount, catalog.error)
    }
    fun goHome() {
        showOrders = false
        selectedProduct = null; selectedCamp = null; tab = 0
        category = "Tümü"; query = ""
    }
    fun changeQuantity(product: Product, quantity: Int) {
        val count = customer.changeQuantity(product, quantity)
        if (count > 0 && quantity > 0) scope.launch { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar("${product.name} · Sepette $count adet") }
    }
    fun isFavorite(camp: Campsite) = camp.id in favorites || camp.name in favorites
    fun toggleFavorite(camp: Campsite) = customer.toggleFavorite(camp)
    BackHandler(enabled = !catalog.isAdmin && (selectedProduct != null || selectedCamp != null || showOrders)) {
        showOrders = false; selectedProduct = null; selectedCamp = null
    }
    LaunchedEffect(authController.account?.uid) {
        favoritesOnly = false
        favoriteCategory = 0
        campQuery = ""
        checkout = false
        showOrders = false
        tab = 0
        selectedProduct = null
        selectedCamp = null
    }
    PusulaTheme(dark = dark) {
        AppUpdatePrompt()
        if (authController.account == null || !authController.canUseApp) {
            Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
                topBar = { CenterAlignedTopAppBar(title = { PusulaBrand() }, navigationIcon = { if (authMode != "login") NavigationArrow { authMode = "login"; authController.clearMessage() } }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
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
            AdminWorkspace(authController, catalog, orders, dark) { customer.setDarkTheme(it) }
            return@PusulaTheme
        }
        if (checkout) AlertDialog(onDismissRequest = { if (!orders.busy) checkout = false },
            title = { Text("Kamp çantan hazır mı?") }, text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { Text("Toplam ${money(cartTotal(cart, catalog.products))}. Sipariş admin onayına gönderilecek. Bu aşamada ödeme alınmaz."); orders.error?.let { Text(it, color = MaterialTheme.colorScheme.error) } } },
            confirmButton = { Button(enabled = !orders.busy, onClick = { authController.account?.let { account ->
                orders.create(cart, catalog.products, account.name) { customer.clearCartFor(account.uid); checkout = false; showOrders = true }
            } }) { Text(if (orders.busy) "Gönderiliyor…" else "Sipariş oluştur") } },
            dismissButton = { TextButton(enabled = !orders.busy, onClick = { checkout = false }) { Text("Sepete dön") } })
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = { CenterAlignedTopAppBar(
                title = { TextButton(onClick = { goHome() }) { PusulaBrand() } },
                actions = { LocalWeatherIndicator() },
                navigationIcon = {
                    if (showOrders || selectedProduct != null || selectedCamp != null) NavigationArrow {
                        when {
                            showOrders -> { showOrders = false; tab = 4 }
                            selectedProduct != null -> { selectedProduct = null }
                            else -> selectedCamp = null
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) },
            bottomBar = {
                if (!keyboardIsVisible()) PusulaNavigationBar(tab) { index ->
                    showOrders = false; tab = index
                    selectedProduct = null; selectedCamp = null
                }
            }
        ) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { Text(when { showOrders -> "Siparişlerim"; tab == 1 -> "Kamp rotaları"; tab == 2 -> "Favorilerim"; tab == 3 -> "Kamp hazırlığım"; tab == 4 -> "Hesabım"; catalog.confirmed -> "Mağaza • Güncel ürünler"; else -> "Mağaza • Veriler yükleniyor" }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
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
                        productDetailItems(product, cart[product.id] ?: 0, product.id in productFavorites, { customer.toggleProductFavorite(product.id) }) { changeQuantity(product, (cart[product.id] ?: 0) + 1) }
                        }
                    }
                    selectedCamp != null -> {
                        val camp = campFeed.allCamps.firstOrNull { it.id == selectedCamp }
                        if (camp == null) { item { InfoCard("Yer bulunamadı", "Keşfet ekranından yeni bir yer seçebilirsin.") } } else {
                        campDetailItems(camp, isFavorite(camp)) { toggleFavorite(camp) }
                        }
                    }
                    tab == 0 -> {
                        storeItems(catalog.products, catalog.loading, catalog.error, query, category,
                            onQueryChange = { query = it }, onCategoryChange = { category = it },
                            onSelectProduct = { selectedProduct = it }, favoriteProductIds = productFavorites, onToggleProductFavorite = customer::toggleProductFavorite)
                    }
                    tab == 1 -> {
                        val camps = mapCamps.filter { camp ->
                            (campCategory == "Tümü" || camp.category.contains(campCategory)) &&
                            (!favoritesOnly || isFavorite(camp)) &&
                            (camp.name.contains(campQuery, ignoreCase = true) || camp.city.contains(campQuery, ignoreCase = true))
                        }
                        campExploreItems(campFeed, camps, campQuery, campCategory, favoritesOnly, favorites.size,
                            onQuery = { campQuery = it }, onCategory = { campCategory = it },
                            onFavoritesOnly = { favoritesOnly = !favoritesOnly }, isFavorite = ::isFavorite,
                            onToggleFavorite = ::toggleFavorite, onSelect = { selectedCamp = it }, onRefresh = { campAttempt++ })
                    }
                    tab == 2 -> {
                        favoriteCategories(favoriteCategory) { favoriteCategory = it }
                        if (favoriteCategory == 0) {
                            favoriteProductItems(catalog.products, productFavorites, catalog.loading,
                                onSelect = { selectedProduct = it }, onToggle = customer::toggleProductFavorite, onStore = { tab = 0 })
                        } else {
                            favoriteCampItems(campFeed.allCamps, favorites, campsLoading,
                                onSelect = { selectedCamp = it }, onToggle = { toggleFavorite(it) }, onExplore = { tab = 1 })
                            campsError?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
                        }
                    }
                    tab == 3 -> {
                        cartItems(catalog.products, cart, catalog.confirmed, orders.busy, orders.error,
                            onQuantity = ::changeQuantity, onCheckout = { checkout = true }, onStore = { tab = 0 })
                    }
                    else -> {
                        profileItems(favorites.size + productFavorites.size, cart.values.sum(), dark,
                            onDarkChange = { customer.setDarkTheme(it) },
                            onOrders = { showOrders = true }, onFavorites = { tab = 2 }) {
                            AuthPanel(authController, authMode, isAdmin = false) { authMode = it }
                        }

                    }
                }
            }
        }
    }
}

@Composable internal fun Heading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { Text(title, style = MaterialTheme.typography.headlineMedium); Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}
@Composable internal fun InfoCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, style = MaterialTheme.typography.titleMedium); Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
}
