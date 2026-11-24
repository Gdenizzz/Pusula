package com.pusula.app

import com.pusula.app.ui.favorites.favoriteCampItems
import com.pusula.app.ui.favorites.favoriteCategories
import com.pusula.app.ui.favorites.favoriteProductItems
import com.pusula.app.ui.store.storeItems
import com.pusula.app.ui.store.productDetailItems

import com.pusula.app.ui.weather.WeatherIndicatorContent
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pusula.app.auth.*
import com.pusula.app.admin.*
import com.pusula.app.data.*

// One catalog: every screen has matching light/dark variants at the same size.
// Samples and no-op actions keep Studio away from Firebase, HTTP and persistent storage.
@Preview(name = "Mağaza · Açık", group = "01 · Mağaza", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Mağaza · Koyu", group = "01 · Mağaza", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun StorePreview() {
    var query by remember { mutableStateOf("") }; var category by remember { mutableStateOf("Tümü") }
    PreviewScreen { storeItems(DemoCatalog.products, false, null, query, category, { query = it }, { category = it }, {}) }
}

@Preview(name = "Mağaza – Küçük telefon · Açık", group = "01 · Mağaza", showBackground = true, widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Mağaza – Küçük telefon · Koyu", group = "01 · Mağaza", showBackground = true, widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun StoreCompactPreview() {
    PreviewScreen { storeItems(DemoCatalog.products, false, null, "", "Tümü", {}, {}, {}) }
}

@Preview(name = "Ürün detayı · Açık", group = "02 · Ürün", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Ürün detayı · Koyu", group = "02 · Ürün", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun ProductDetailPreview() {
    var quantity by remember { mutableIntStateOf(0) }
    PreviewScreen(back = true) { productDetailItems(DemoCatalog.products.first(), quantity) { quantity++ } }
}

@Preview(name = "Giriş · Açık", group = "03 · Hesap", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Giriş · Koyu", group = "03 · Hesap", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun LoginPreview() {
    AuthPreview("login")
}

@Preview(name = "Kayıt · Açık", group = "03 · Hesap", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Kayıt · Koyu", group = "03 · Hesap", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun RegisterPreview() {
    AuthPreview("register")
}

@Preview(name = "Şifre sıfırlama · Açık", group = "03 · Hesap", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Şifre sıfırlama · Koyu", group = "03 · Hesap", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun PasswordResetPreview() {
    AuthPreview("reset")
}

@Preview(name = "E-posta doğrulama · Açık", group = "03 · Hesap", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "E-posta doğrulama · Koyu", group = "03 · Hesap", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun EmailVerificationPreview() {
    PreviewFrame(signedIn = false) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), contentPadding = PaddingValues(20.dp)) {
            item { AuthPanelContent(account = Account("preview", "ornek@example.com", "Örnek Kullanıcı", false)) }
        }
    }
}

@Preview(name = "Keşfet – Kamp haritası · Açık", group = "04 · Kamp alanları", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Keşfet – Kamp haritası · Koyu", group = "04 · Kamp alanları", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun ExploreMapPreview() {
    var query by remember { mutableStateOf("") }; var category by remember { mutableStateOf("Tümü") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(setOf(PreviewFixtures.camps.first().id)) }
    val camps = PreviewFixtures.camps.filter { (category == "Tümü" || it.category.contains(category)) &&
        (!favoritesOnly || it.id in favorites) && (it.name.contains(query, true) || it.city.contains(query, true)) }
    val feed = CampFeed(CampSnapshot(PreviewFixtures.camps, PreviewFixtures.camps, 1794556800000))
    PreviewScreen(selectedTab = 1, initialItem = 0) {
        campExploreItems(feed, camps, query, category, favoritesOnly, favorites.size,
            { query = it }, { category = it }, { favoritesOnly = !favoritesOnly },
            { it.id in favorites }, { camp -> favorites = if (camp.id in favorites) favorites - camp.id else favorites + camp.id }, {}, {})
    }
}

@Preview(name = "Keşfet – Kamp listesi · Açık", group = "04 · Kamp alanları", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Keşfet – Kamp listesi · Koyu", group = "04 · Kamp alanları", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun ExploreListPreview() {
    var query by remember { mutableStateOf("") }; var category by remember { mutableStateOf("Tümü") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(setOf(PreviewFixtures.camps.first().id)) }
    val camps = PreviewFixtures.camps.filter { (category == "Tümü" || it.category.contains(category)) &&
        (!favoritesOnly || it.id in favorites) && (it.name.contains(query, true) || it.city.contains(query, true)) }
    val feed = CampFeed(CampSnapshot(PreviewFixtures.camps, PreviewFixtures.camps, 1794556800000))
    PreviewScreen(selectedTab = 1, initialItem = 2) {
        campExploreItems(feed, camps, query, category, favoritesOnly, favorites.size,
            { query = it }, { category = it }, { favoritesOnly = !favoritesOnly },
            { it.id in favorites }, { camp -> favorites = if (camp.id in favorites) favorites - camp.id else favorites + camp.id }, {}, {})
    }
}

@Preview(name = "Kamp alanı detayı · Açık", group = "04 · Kamp alanları", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Kamp alanı detayı · Koyu", group = "04 · Kamp alanları", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun CampDetailPreview() {
    var favorite by remember { mutableStateOf(false) }
    PreviewScreen(selectedTab = 1, back = true) { campDetailItems(PreviewFixtures.camps.first(), favorite) { favorite = !favorite } }
}

@Preview(name = "Favorilerim · Açık", group = "05 · Favoriler", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Favorilerim · Koyu", group = "05 · Favoriler", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun FavoritesPreview() {
    var favorites by remember { mutableStateOf(PreviewFixtures.camps.map { it.id }.toSet()) }
    PreviewScreen(selectedTab = 2) { favoriteCampItems(PreviewFixtures.camps, favorites, false, {}, { favorites = favorites - it.id }, {}) }
}

@Preview(name = "Sepet · Açık", group = "06 · Sepet ve sipariş", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Sepet · Koyu", group = "06 · Sepet ve sipariş", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun CartPreview() {
    val products = DemoCatalog.products.take(2)
    val cart = remember { mutableStateMapOf<String, Int>().apply { products.forEach { put(it.id, 1) } } }
    PreviewScreen(selectedTab = 3) { cartItems(products, cart, true, false, null,
        { product, count -> if (count <= 0) cart.remove(product.id) else cart[product.id] = count }, {}, {}) }
}

@Preview(name = "Siparişlerim · Açık", group = "06 · Sepet ve sipariş", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Siparişlerim · Koyu", group = "06 · Sepet ve sipariş", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun CustomerOrdersPreview() {
    PreviewScreen(selectedTab = 4, back = true) {
        item { Heading("Siparişlerim", "Kamp hazırlığının durumunu buradan takip et.") }
        PreviewFixtures.orders.forEach { order -> item { OrderCard(order, false, onSave = {}, onDecision = {}) } }
    }
}

@Preview(name = "Profil · Açık", group = "07 · Profil", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Profil · Koyu", group = "07 · Profil", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun CustomerProfilePreview() {
    val systemDark = isSystemInDarkTheme()
    var dark by remember(systemDark) { mutableStateOf(systemDark) }
    PreviewScreen(selectedTab = 4, dark = dark) {
        profileItems(2, 3, dark, { dark = it }, {}, {}) {
            AuthPanelContent(account = previewAccount, accountSettings = { AccountSummary(it, false, onSettings = {}, onSignOut = {}) })
        }
    }
}

@Preview(name = "Yönetim paneli · Açık", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Yönetim paneli · Koyu", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun AdminDashboardPreview() {
    PreviewScreen(adminSection = "dashboard") { item { AdminDashboard(DemoCatalog.products.size, 3, {}, {}, {}) } }
}

@Preview(name = "Yönetici – Kamp alanları · Açık", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Yönetici – Kamp alanları · Koyu", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun AdminCampsPreview() {
    PreviewScreen(adminSection = "camps", back = true) {
        adminCampItems(PreviewFixtures.camps, false, null, "", "Tümü", {}, {}, {}, {})
    }
}

@Preview(name = "Yönetici – Siparişler · Açık", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Yönetici – Siparişler · Koyu", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun AdminOrdersPreview() {
    PreviewScreen(adminSection = "orders", back = true) {
        item { Heading("Sipariş yönetimi", "Onay sırasında fiyat ve stok tekrar kontrol edilir.") }
        PreviewFixtures.orders.forEach { order -> item { OrderCard(order, true, onSave = {}, onDecision = {}) } }
    }
}

@Preview(name = "Sipariş bildirimleri · Açık", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Sipariş bildirimleri · Koyu", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun AdminNotificationPreview() {
    PreviewScreen(adminSection = "notifications", back = true) {
        adminNotificationItems(PreviewFixtures.orders, setOf("preview-order-2"), false, null, {}, {})
    }
}

@Preview(name = "Yönetici – Profil · Açık", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Yönetici – Profil · Koyu", group = "08 · Yönetim", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun AdminProfilePreview() {
    PreviewScreen(adminSection = "profile") {
        item { Heading("Yönetici profilim", "Yönetici hesap bilgileri ve tercihler.") }
        item { AuthPanelContent(account = previewAccount, accountSettings = { AccountSummary(it, true, onSettings = {}, onSignOut = {}) }) }
        item { Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(18.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Koyu tema"); Switch(checked = isSystemInDarkTheme(), onCheckedChange = {})
        } } }
    }
}

@Preview(name = "Kamp hava durumu · Açık", group = "09 · Hava durumu", showBackground = true, widthDp = 412, heightDp = 1000, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Kamp hava durumu · Koyu", group = "09 · Hava durumu", showBackground = true, widthDp = 412, heightDp = 1000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun CampWeatherPreview() {
    PreviewScreen(selectedTab = 1, back = true) {
        item { Text(PreviewFixtures.camps.first().name, style = MaterialTheme.typography.titleLarge) }
        item { CampWeatherContent(CampWeatherState(PreviewFixtures.weather)) {} }
    }
}

@Preview(name = "Hava durumu – Bağlantı hatası · Açık", group = "09 · Hava durumu", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Hava durumu – Bağlantı hatası · Koyu", group = "09 · Hava durumu", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun CampWeatherErrorPreview() {
    PreviewScreen(selectedTab = 1, back = true) { item { CampWeatherContent(CampWeatherState(error = true)) {} } }
}

@Preview(name = "Tüm ürün görselleri · Açık", group = "10 · Görsel kataloğu", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Tüm ürün görselleri · Koyu", group = "10 · Görsel kataloğu", showBackground = true, widthDp = 412, heightDp = 915, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable private fun ProductIllustrationsPreview() {
    PreviewScreen {
        DemoCatalog.products.forEach { product -> item { Card { Column(Modifier.padding(12.dp)) {
            ProductPhoto(null, product.symbol, product.name, Modifier.fillMaxWidth().height(150.dp), productId = product.id)
            Text(product.name, style = MaterialTheme.typography.titleMedium)
        } } } }
    }
}

private val previewAccount = Account("preview-customer", "ornek@example.com", "Örnek Kullanıcı", true)

@Composable private fun AuthPreview(initialMode: String) {
    var mode by remember { mutableStateOf(initialMode) }
    PreviewFrame(signedIn = false, back = mode != "login", onBack = { mode = "login" }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            if (mode != "reset") item { OutdoorHero("Maceran burada başlıyor.", "Kamp ekipmanlarını ve kamp alanlarını keşfetmek için giriş yap veya hesap oluştur.") }
            item { AuthPanelContent(mode = mode, onModeChange = { mode = it }) }
        }
    }
}

@Composable private fun PreviewScreen(
    selectedTab: Int = 0, back: Boolean = false, adminSection: String? = null, initialItem: Int = 0,
    dark: Boolean = isSystemInDarkTheme(), content: LazyListScope.() -> Unit
) {
    PreviewFrame(dark = dark, back = back, selectedTab = selectedTab, adminSection = adminSection) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), state = rememberLazyListState(initialFirstVisibleItemIndex = initialItem),
            contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun PreviewFrame(
    dark: Boolean = isSystemInDarkTheme(), signedIn: Boolean = true, back: Boolean = false, selectedTab: Int = 0,
    onBack: () -> Unit = {}, adminSection: String? = null, content: @Composable (PaddingValues) -> Unit
) {
    PusulaTheme(dark) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = { CenterAlignedTopAppBar(title = { PusulaBrand() },
                navigationIcon = { if (back) NavigationArrow(onBack) },
                actions = { if (adminSection != null) IconButton(onClick = {}) {
                    Icon(painterResource(R.drawable.ic_notifications), contentDescription = "Bildirimler", modifier = Modifier.size(26.dp))
                } },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) },
            bottomBar = { if (adminSection != null) AdminNavigationBar(adminSection) {} else if (signedIn && !keyboardIsVisible()) PusulaNavigationBar(selectedTab) {} },
            content = content)
    }
}

@Preview(name = "Bulunduğum yerde hava · Açık", group = "04 · Kamp alanları", showBackground = true)
@Composable private fun LocalWeatherLightPreview() { PreviewScreen(dark = false) { item { WeatherIndicatorContent(com.pusula.app.presentation.LocalWeatherState(weather = PreviewFixtures.weather), true, {}) } } }

@Preview(name = "Bulunduğum yerde hava · Koyu", group = "04 · Kamp alanları", showBackground = true)
@Composable private fun LocalWeatherDarkPreview() { PreviewScreen(dark = true) { item { WeatherIndicatorContent(com.pusula.app.presentation.LocalWeatherState(weather = PreviewFixtures.weather), true, {}) } } }

@Preview(name = "Konum izni · Hava durumu", group = "04 · Kamp alanları", showBackground = true)
@Composable private fun LocalWeatherPermissionPreview() { PreviewScreen(dark = false) { item { WeatherIndicatorContent(com.pusula.app.presentation.LocalWeatherState(), false, {}) } } }

@Preview(name = "Favori ürünler · Açık", group = "03 · Favoriler", showBackground = true)
@Composable private fun FavoriteProductsLightPreview() { FavoriteProductsPreview(false) }

@Preview(name = "Favori ürünler · Koyu", group = "03 · Favoriler", showBackground = true)
@Composable private fun FavoriteProductsDarkPreview() { FavoriteProductsPreview(true) }

@Composable private fun FavoriteProductsPreview(dark: Boolean) {
    PreviewScreen(dark = dark, selectedTab = 2) {
        favoriteCategories(0) {}
        favoriteProductItems(DemoCatalog.products, setOf(DemoCatalog.products.first().id), false, {}, {}, {})
    }
}
