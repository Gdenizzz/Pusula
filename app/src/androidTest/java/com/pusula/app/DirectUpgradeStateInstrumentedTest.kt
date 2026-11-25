package com.pusula.app

import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.LocalPreferences
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class DirectUpgradeStateInstrumentedTest {
    @Test fun existingPreferencesSurviveSignedApkUpgrade() {
        val phase = InstrumentationRegistry.getArguments().getString("upgradePhase")
        assumeTrue(phase == "seed" || phase == "verify")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = LocalPreferences(context, "upgrade-test-user")
        if (phase == "seed") {
            preferences.saveProductFavorites(setOf("tent")); preferences.saveCart(mapOf("tent" to 2)); preferences.saveFavorites(setOf("osm/upgrade-test")); preferences.saveDarkTheme(true)
            assertTrue(context.getSharedPreferences("pusula_preferences", 0).edit().putBoolean("upgrade_seed_written", true).commit())
        } else {
            assertEquals(setOf("tent"), preferences.loadProductFavorites())
            assertEquals(mapOf("tent" to 2), preferences.loadCart())
            assertEquals(setOf("osm/upgrade-test"), preferences.loadFavorites())
            assertTrue(preferences.loadDarkTheme())
            @Suppress("DEPRECATION")
            assertEquals(BuildConfig.VERSION_CODE, context.packageManager.getPackageInfo(context.packageName, 0).versionCode)
            preferences.clearAccount(); preferences.saveDarkTheme(false)
        }
    }
}
