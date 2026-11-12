package com.pusula.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pusula.app.auth.AuthPanelContent
import com.pusula.app.data.DemoCatalog
import com.pusula.app.admin.adminNotificationItems

// These previews use the real UI with sample data, without Firebase, storage or WebView.
@Preview(name = "Mağaza - Açık", group = "Mağaza", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun StoreLightPreview() { StorePreview() }

@Preview(name = "Mağaza - Koyu", group = "Mağaza", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun StoreDarkPreview() { StorePreview(dark = true) }

@Preview(name = "Mağaza - Küçük telefon", group = "Mağaza", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun StoreCompactPreview() { StorePreview() }

@Preview(name = "Ürün detayı", group = "Ürün", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ProductDetailPreview() {
    PreviewFrame(back = true) { padding ->
        var quantity by remember { mutableIntStateOf(0) }
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Text("Mağaza • Güncel ürünler", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
            productDetailItems(DemoCatalog.products.first(), quantity) { quantity++ }
        }
    }
}

@Preview(name = "Giriş", group = "Hesap", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LoginPreview() { AuthPreview("login") }

@Preview(name = "Kayıt", group = "Hesap", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun RegisterPreview() { AuthPreview("register") }

@Preview(name = "Şifre sıfırlama", group = "Hesap", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun PasswordResetPreview() { AuthPreview("reset") }

@Composable
private fun StorePreview(dark: Boolean = false) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tümü") }
    PreviewFrame(dark = dark) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Text("Mağaza • Güncel ürünler", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
            storeItems(DemoCatalog.products, false, null, query, category,
                onQueryChange = { query = it }, onCategoryChange = { category = it }, onSelectProduct = {})
        }
    }
}

@Composable
private fun AuthPreview(initialMode: String) {
    var mode by remember { mutableStateOf(initialMode) }
    PreviewFrame(signedIn = false, back = mode != "login", onBack = { mode = "login" }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).imePadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            if (mode != "reset") item { OutdoorHero("Maceran burada başlıyor.", "Kamp ekipmanlarını ve kamp alanlarını keşfetmek için giriş yap veya hesap oluştur.") }
            item { AuthPanelContent(mode = mode, onModeChange = { mode = it }) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreviewFrame(
    dark: Boolean = false, signedIn: Boolean = true, back: Boolean = false, selectedTab: Int = 0,
    onBack: () -> Unit = {}, navigation: (@Composable () -> Unit)? = null, content: @Composable (PaddingValues) -> Unit
) {
    PusulaTheme(dark) {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = { CenterAlignedTopAppBar(
                title = { PusulaBrand() },
                navigationIcon = { if (back) NavigationArrow(onBack) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) },
            bottomBar = { if (navigation != null) navigation() else if (signedIn) PusulaNavigationBar(selectedTab) {} },
            content = content
        )
    }
}

@Preview(name = "Tum urun gorselleri", group = "Urunler", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ProductIllustrationsPreview() {
    PusulaTheme {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(DemoCatalog.products.size) { index ->
                val product = DemoCatalog.products[index]
                Card {
                    Column(Modifier.padding(12.dp)) {
                        ProductPhoto(null, product.symbol, product.name, Modifier.fillMaxWidth().height(150.dp), productId = product.id)
                        Text(product.name, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Preview(name = "Yonetim paneli", group = "Admin", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun AdminDashboardPreview() {
    PreviewFrame(back = true, signedIn = false, navigation = { com.pusula.app.admin.AdminNavigationBar("dashboard") {} }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp)) {
            item { com.pusula.app.admin.AdminDashboard(DemoCatalog.products.size, 3, {}, {}, {}) }
        }
    }
}

@Preview(name = "Favorilerim", group = "Kamp", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun FavoritesPreview() {
    PreviewFrame(selectedTab = 2) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            favoriteCampItems(listOf(previewCamp), setOf(previewCamp.id), false, {}, {}, {})
        }
    }
}

private val previewCamp = com.pusula.app.data.Campsite("Örnek Kamp Alanı", "Örnek il", "Önizleme verisi", "WC · Duş", "https://www.openstreetmap.org", "Örnek kamp", "Doğa", "Yalnızca tasarım önizlemesi", "preview/camp")


@Preview(name = "Sipariş bildirimleri", group = "Admin", showBackground = true, widthDp = 412, heightDp = 915)
@Composable private fun AdminNotificationPreview() {
    val sample = listOf(
        com.pusula.app.data.Order("preview-order-1", "preview-customer", "Örnek Müşteri", "pending", emptyList(), 349900, 1794480000000),
        com.pusula.app.data.Order("preview-order-2", "preview-customer", "Örnek Müşteri", "approved", emptyList(), 64900, 1794470000000)
    )
    PreviewFrame(back = true, signedIn = false) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            adminNotificationItems(sample, setOf("preview-order-2"), false, null, {}, {})
        }
    }
}
