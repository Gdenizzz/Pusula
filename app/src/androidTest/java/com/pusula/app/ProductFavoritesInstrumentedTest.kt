package com.pusula.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import com.pusula.app.presentation.*
import com.pusula.app.ui.favorites.*
import com.pusula.app.ui.store.productGridItems
import com.pusula.app.ui.weather.WeatherIndicatorContent
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class ProductFavoritesInstrumentedTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private fun find(node: AccessibilityNodeInfo?, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (node == null) return null
        if (predicate(node)) return node
        for (i in 0 until node.childCount) find(node.getChild(i), predicate)?.let { return it }
        return null
    }
    private fun waitNode(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        repeat(100) { find(instrumentation.uiAutomation.rootInActiveWindow, predicate)?.let { return it }; Thread.sleep(100) }
        error("Expected favorites control was not found")
    }
    private fun tap(node: AccessibilityNodeInfo) {
        var control = node
        while (!control.isClickable && control.parent != null) control = control.parent
        assertTrue(control.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        instrumentation.waitForIdleSync(); Thread.sleep(300)
    }
    private fun save(name: String) {
        val folder = File(instrumentation.targetContext.getExternalFilesDir(null), "favorites-106").apply { mkdirs() }
        instrumentation.uiAutomation.takeScreenshot()?.let { bitmap ->
            File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }; bitmap.recycle()
        }
    }
    @OptIn(ExperimentalMaterial3Api::class)
    @Test fun productHeartPersistsAndFavoriteCategoriesRemainSeparate() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("favoritesUiProbe") == "true")
        val context = instrumentation.targetContext
        val preferences = LocalPreferences(context, "ui-product-favorite-test").apply { clearAccount() }
        val vm = CustomerViewModel(LocalUserPreferencesRepository(context)).apply { bindAccount("ui-product-favorite-test") }
        val product = DemoCatalog.products.first(); val camp = PreviewFixtures.camps.first()
        vm.toggleFavorite(camp)
        var productSelections = 0
        val automation = instrumentation.uiAutomation
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        try {
            instrumentation.runOnMainSync { activity.setContent { PusulaTheme(false) {
                val state by vm.state.collectAsState()
                var showFavorites by remember { mutableStateOf(false) }
                var category by remember { mutableIntStateOf(0) }
                Scaffold(topBar = { CenterAlignedTopAppBar(title = { PusulaBrand() }, actions = { WeatherIndicatorContent(LocalWeatherState(weather = PreviewFixtures.weather), true, {}) }) }) { padding ->
                    LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item { Button(onClick = { showFavorites = true }) { Text("Favorilerim") } }
                        if (!showFavorites) productGridItems(listOf(product), state.productFavorites, { productSelections++ }, vm::toggleProductFavorite)
                        else {
                            favoriteCategories(category) { category = it }
                            if (category == 0) favoriteProductItems(listOf(product), state.productFavorites, false, { productSelections++ }, vm::toggleProductFavorite, {})
                            else favoriteCampItems(listOf(camp), state.favorites, false, {}, {}, {})
                        }
                    }
                }
            } } }
            tap(waitNode { it.contentDescription?.toString() == "${product.name} · Favorilere ekle" })
            instrumentation.runOnMainSync {
                assertEquals(setOf(product.id), vm.state.value.productFavorites); assertEquals(0, productSelections)
                val reopened = CustomerViewModel(LocalUserPreferencesRepository(context)); reopened.bindAccount("ui-product-favorite-test")
                assertEquals(setOf(product.id), reopened.state.value.productFavorites)
            }
            val heart = waitNode { it.contentDescription?.toString() == "${product.name} · Favorilerden çıkar" }
            val heartBounds = Rect(); heart.getBoundsInScreen(heartBounds)
            val pixels = requireNotNull(instrumentation.uiAutomation.takeScreenshot())
            var redPixels = 0
            for (y in heartBounds.top.coerceAtLeast(0) until heartBounds.bottom.coerceAtMost(pixels.height)) {
                for (x in heartBounds.left.coerceAtLeast(0) until heartBounds.right.coerceAtMost(pixels.width)) {
                    val color = pixels.getPixel(x,y); val r = android.graphics.Color.red(color); val g = android.graphics.Color.green(color); val b = android.graphics.Color.blue(color)
                    if (r > 150 && r > g * 1.3 && r > b * 1.2) redPixels++
                }
            }
            pixels.recycle(); assertTrue("Selected product heart must be red", redPixels > 8)
            tap(waitNode { it.text?.toString() == "Favorilerim" })
            waitNode { it.text?.toString() == product.name }; save("favorite-products")
            tap(waitNode { it.text?.toString() == "Kamp alanları" })
            waitNode { it.text?.toString() == camp.name }
            assertNull(find(automation.rootInActiveWindow) { it.text?.toString() == product.name }); save("favorite-camps")
            tap(waitNode { it.text?.toString() == "Ürünler" })
            tap(waitNode { it.contentDescription?.toString() == "${product.name} · Favorilerden çıkar" })
            waitNode { it.text?.toString() == "Henüz favori ürünün yok." }
            assertTrue(preferences.loadProductFavorites().isEmpty()); assertEquals(setOf(camp.id), preferences.loadFavorites())
        } finally { instrumentation.runOnMainSync { activity.finish() }; preferences.clearAccount() }
    }
}
