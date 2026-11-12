package com.pusula.app.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pusula.app.NavigationArrow
import com.pusula.app.OrderPanel
import com.pusula.app.PusulaBrand
import com.pusula.app.auth.AuthController
import com.pusula.app.auth.AuthPanel
import com.pusula.app.data.Orders
import com.pusula.app.data.ProductCatalog
import com.pusula.app.data.Campsite
import com.pusula.app.data.DemoCatalog
import com.pusula.app.data.MapCampRepository
import com.pusula.app.campDetailItems
import androidx.compose.ui.platform.LocalContext

/** Separate workspace: no customer cart, favorites, exploration or checkout routes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminWorkspace(auth: AuthController, catalog: ProductCatalog, orders: Orders, dark: Boolean, onDarkChange: (Boolean) -> Unit) {
    var section by rememberSaveable(auth.account?.uid) { mutableStateOf("dashboard") }
    val context = LocalContext.current
    var selectedCamp by rememberSaveable(auth.account?.uid) { mutableStateOf<String?>(null) }
    var campQuery by rememberSaveable { mutableStateOf("") }
    var campCategory by rememberSaveable { mutableStateOf("Tümü") }
    var campAttempt by remember { mutableIntStateOf(0) }
    var campsLoading by remember { mutableStateOf(section == "camps") }
    var campsError by remember { mutableStateOf<String?>(null) }
    val camps by produceState<List<Campsite>>(emptyList(), section == "camps", campAttempt) {
        if (section == "camps") {
            campsLoading = true; campsError = null
            try { value = MapCampRepository.load(context) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (_: Exception) { campsError = "Kamp alanları okunamadı. Yeniden dene." }
            finally { campsLoading = false }
        }
    }
    var editing by remember { mutableStateOf(false) }
    var seedConfirmation by remember { mutableStateOf(false) }
    val users = remember { AdminAccounts() }
    DisposableEffect(users, auth.account?.uid) { users.start(); onDispose { users.stop() } }
    fun back() {
        if (section == "camps" && selectedCamp != null) selectedCamp = null
        else if (section == "products" && editing) { editing = false; catalog.clearWriteMessage() }
        else { section = "dashboard"; selectedCamp = null; editing = false }
    }
    BackHandler(enabled = section != "dashboard", onBack = ::back)
    if (seedConfirmation) AlertDialog(
        onDismissRequest = { seedConfirmation = false }, title = { Text("Eksik örnek ürünleri ekle") },
        text = { Text("Mevcut fiyat ve stoklar korunur. Yalnızca eksik örnek ürün kayıtları eklenir.") },
        confirmButton = { Button(onClick = { seedConfirmation = false; catalog.seedProducts() }, enabled = !catalog.seeding) { Text("Ürünleri ekle") } },
        dismissButton = { OutlinedButton(onClick = { seedConfirmation = false }) { Text("Vazgeç") } }
    )
    Scaffold(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = { CenterAlignedTopAppBar(
            title = { TextButton(onClick = { section = "dashboard"; selectedCamp = null; editing = false }) { PusulaBrand() } },
            navigationIcon = { if (section != "dashboard") NavigationArrow(::back) },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) },
        bottomBar = {
            AdminNavigationBar(section) { section = it; selectedCamp = null; editing = false }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Text("PUSULA YÖNETİM", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium) }
            if (catalog.adminLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (section == "camps") {
                val camp = (DemoCatalog.campsites + camps).firstOrNull { it.id == selectedCamp }
                if (selectedCamp == null) {
                    adminCampItems(camps, campsLoading, campsError, campQuery, campCategory,
                        onQuery = { campQuery = it }, onCategory = { campCategory = it }, onSelect = { selectedCamp = it }, onRetry = { campAttempt++ })
                } else if (camp != null) {
                    campDetailItems(camp)
                } else item { Text(if (campsLoading) "Kamp alanı hazırlanıyor…" else "Kamp alanı bulunamadı.") }
            } else item {
                when (section) {
                    "products" -> AdminProducts(catalog, editing) { editing = it }
                    "users" -> AdminUsers(users, auth.account!!.uid)
                    "orders" -> OrderPanel(orders, auth.account!!.uid, true)
                    "audit" -> AdminAudit(users)
                    "profile" -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Yönetici profilim", style = MaterialTheme.typography.headlineMedium)
                        AuthPanel(auth, isAdmin = true)
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Koyu tema")
                                Switch(checked = dark, onCheckedChange = onDarkChange)
                            }
                        }
                    }
                    else -> AdminDashboard(catalog.allProducts.size, orders.list.count { it.status == "pending" },
                        onSection = { section = it }, onProfile = { section = "profile" }, onSeed = { seedConfirmation = true })
                }
            }
            catalog.seedMessage?.let { item { Text(it) } }
        }
    }
}

@Composable
internal fun AdminNavigationBar(section: String, onSection: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
        listOf("dashboard" to "Özet", "products" to "Ürünler", "users" to "Üyeler", "orders" to "Sipariş", "profile" to "Profil").forEach { (key, title) ->
            val selected = section == key || (key == "dashboard" && section in listOf("audit", "camps"))
            val icon = when (key) {
                "dashboard" -> com.pusula.app.R.drawable.ic_nav_dashboard
                "products" -> com.pusula.app.R.drawable.ic_nav_products
                "users" -> com.pusula.app.R.drawable.ic_nav_users
                "orders" -> com.pusula.app.R.drawable.ic_nav_orders
                else -> com.pusula.app.R.drawable.ic_nav_profile
            }
            NavigationBarItem(selected = selected, onClick = { onSection(key) },
                icon = { Icon(androidx.compose.ui.res.painterResource(icon), contentDescription = null, modifier = Modifier.size(28.dp)) },
                label = { Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1,
                    fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium) })
        }
    }
}
