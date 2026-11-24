package com.pusula.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.ui.weather.WeatherIndicatorContent
import com.pusula.app.presentation.LocalWeatherState
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

class UiLayoutInstrumentedTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private fun find(node: AccessibilityNodeInfo?, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (node == null) return null
        if (predicate(node)) return node
        for (index in 0 until node.childCount) find(node.getChild(index), predicate)?.let { return it }
        return null
    }
    private fun save(name: String) {
        val folder = File(instrumentation.targetContext.getExternalFilesDir(null), "ui-105").apply { mkdirs() }
        requireNotNull(instrumentation.uiAutomation.takeScreenshot()).let { bitmap ->
            File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
        }
    }
    private fun activity(): MainActivity = instrumentation.startActivitySync(Intent(instrumentation.targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity

    @OptIn(ExperimentalMaterial3Api::class)
    @Test fun weatherHeaderAndSystemIconsFollowTheAppTheme() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("uiLayoutProbe") == "true")
        val automation = instrumentation.uiAutomation
        val activity = activity()
        try {
            for (dark in listOf(false, true)) {
                var indicatorHeight = 0
                instrumentation.runOnMainSync { activity.setContent { PusulaTheme(dark) {
                    Scaffold(containerColor = MaterialTheme.colorScheme.background,
                        topBar = { CenterAlignedTopAppBar(title = { PusulaBrand() }, actions = { Box(Modifier.onGloballyPositioned { indicatorHeight = it.size.height }) { WeatherIndicatorContent(LocalWeatherState(weather = PreviewFixtures.weather), true, {}) } }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) },
                        bottomBar = { PusulaNavigationBar(0) {} }) { padding ->
                        LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            item { Text("Mağaza") }
                            item { OutdoorHero("Rotan doğa olsun.", "Kamp için ihtiyacın olan her şey bir arada.") }
                        }
                    }
                } } }
                instrumentation.waitForIdleSync(); Thread.sleep(2000); automation.waitForIdle(500, 5000)
                instrumentation.runOnMainSync {
                    val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    assertEquals(!dark, controller.isAppearanceLightStatusBars)
                    assertEquals(!dark, controller.isAppearanceLightNavigationBars)
                    assertTrue("Weather indicator must stay in the app bar", indicatorHeight >= 48 * activity.resources.displayMetrics.density && indicatorHeight <= 64 * activity.resources.displayMetrics.density)
                }
                save(if (dark) "weather-dark" else "weather-light")
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun loginContentEndsAtTheKeyboardWithoutDuplicatedBottomSpace() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("uiLayoutProbe") == "true")
        val automation = instrumentation.uiAutomation
        val activity = activity()
        try {
            var field: AccessibilityNodeInfo? = null
            for (i in 0 until 100) {
                field = find(automation.rootInActiveWindow) { it.isEditable }
                if (field != null) break
                Thread.sleep(200)
            }
            assertNotNull("Login input not found", field)
            assertTrue(field!!.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            var imeBottom = 0
            for (i in 0 until 100) {
                instrumentation.runOnMainSync { imeBottom = ViewCompat.getRootWindowInsets(activity.window.decorView)?.getInsets(WindowInsetsCompat.Type.ime())?.bottom ?: 0 }
                if (imeBottom > 0) break
                Thread.sleep(200)
            }
            assertTrue("Keyboard did not open", imeBottom > 0)
            Thread.sleep(2000); instrumentation.waitForIdleSync(); automation.waitForIdle(500, 5000)
            val viewport = requireNotNull(find(automation.rootInActiveWindow) { it.isScrollable })
            val bounds = Rect(); viewport.getBoundsInScreen(bounds)
            var expectedBottom = 0
            instrumentation.runOnMainSync {
                val insets = requireNotNull(ViewCompat.getRootWindowInsets(activity.window.decorView))
                expectedBottom = activity.window.decorView.height - insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            }
            save("login-keyboard")
            assertTrue("Unexpected gap above IME: viewport=${bounds.bottom}, keyboard=$expectedBottom", abs(bounds.bottom - expectedBottom) < 8 * activity.resources.displayMetrics.density)
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }
}
