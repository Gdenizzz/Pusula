package com.pusula.app

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.runtime.key
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import com.pusula.app.ui.store.*
import com.pusula.app.ui.favorites.*
import com.pusula.app.ui.weather.WeatherIndicatorContent
import com.pusula.app.presentation.LocalWeatherState
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/** Opt-in asset export from an isolated emulator, using the app's real Compose components. */
class PlayScreenshotsInstrumentedTest {
    @OptIn(ExperimentalMaterial3Api::class)
    @Test fun exportStoreListingScreenshots(): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("playScreenshots") == "true")
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val snapshot = MapCampRepository.load(context)
        val camp = snapshot.camps.firstOrNull { it.city == "Bolu" } ?: snapshot.camps.first()
        val weather = PreviewFixtures.weather // Explicit sample forecast for listing artwork, never a live-data claim.
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        val output = File(context.getExternalFilesDir(null), "play-screenshots").apply { mkdirs() }
        try {
            for (scene in listOf("01-magaza", "02-urun-detayi", "03-kesfet", "04-hava-durumu", "05-sepet", "06-favoriler", "07-magaza-koyu", "08-kesfet-koyu")) {
                instrumentation.runOnMainSync {
                    activity.setContent {
                        val page = when(scene) { "07-magaza-koyu" -> "01-magaza"; "08-kesfet-koyu" -> "03-kesfet"; else -> scene }
                        val selected = when (page) { "03-kesfet", "04-hava-durumu" -> 1; "05-sepet" -> 3; "06-favoriler" -> 2; else -> 0 }
                        key(scene) { PusulaTheme(scene.endsWith("koyu")) {
                            Scaffold(containerColor = MaterialTheme.colorScheme.background,
                                topBar = { CenterAlignedTopAppBar(title = { PusulaBrand() }, actions = { if(page == "01-magaza") WeatherIndicatorContent(LocalWeatherState(weather = weather), true, {}) },
                                    navigationIcon = { if (scene == "02-urun-detayi" || scene == "04-hava-durumu") NavigationArrow {} },
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) },
                                bottomBar = { PusulaNavigationBar(selected) {} }) { padding ->
                                LazyColumn(Modifier.fillMaxSize().padding(padding),
                                    state = rememberLazyListState(0),
                                    contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    when (page) {
                                        "01-magaza" -> {
                                            storeItems(DemoCatalog.products, false, null, "", "Tümü", {}, {}, {}, setOf(DemoCatalog.products.first().id), {})
                                        }
                                        "02-urun-detayi" -> productDetailItems(DemoCatalog.products.first(), 0) {}
                                        "03-kesfet" -> campExploreItems(CampFeed(snapshot), snapshot.camps, "", "Tümü", false, 0, {}, {}, {}, { false }, {}, {}, {})
                                        "04-hava-durumu" -> {
                                            item { Text(camp.name, style = MaterialTheme.typography.titleLarge) }
                                            item { CampWeatherContent(CampWeatherState(weather)) {} }
                                        }
                                        "06-favoriler" -> {
                                            favoriteCategories(0) {}
                                            favoriteProductItems(DemoCatalog.products, setOf(DemoCatalog.products.first().id), false, {}, {}, {})
                                        }
                                        else -> cartItems(DemoCatalog.products, mapOf("tent" to 1, "mat" to 2), true, false, null, { _, _ -> }, {}, {})
                                    }
                                }
                            }
                        }
                    } }
                }
                instrumentation.waitForIdleSync()
                // Capture only the independently created test emulator after its frame has settled.
                Thread.sleep(if (scene.contains("kesfet")) 7000 else 2400)
                instrumentation.waitForIdleSync()
                val bitmap = requireNotNull(instrumentation.uiAutomation.takeScreenshot())
                File(output, "$scene.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                bitmap.recycle()
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }
}
