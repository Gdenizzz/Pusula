package com.pusula.app.updates

import android.content.Intent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.MainActivity
import com.pusula.app.PusulaTheme
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class UpdateProfileUiInstrumentedTest {
    private fun find(node: AccessibilityNodeInfo?, text: String): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.text?.toString() == text) return node
        for (i in 0 until node.childCount) find(node.getChild(i), text)?.let { return it }
        return null
    }
    private fun waitForText(text: String): AccessibilityNodeInfo? {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        repeat(100) { find(automation.rootInActiveWindow, text)?.let { return it }; Thread.sleep(200) }
        return null
    }
    @Test fun profileCheckButtonShowsTheLiveCurrentVersion() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveAppUpdate") == "true")
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val automation = instrumentation.uiAutomation
        val activity = instrumentation.startActivitySync(Intent(instrumentation.targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        try {
            instrumentation.runOnMainSync {
                activity.setContent { PusulaTheme(false) { Surface { Column(Modifier.fillMaxSize().padding(24.dp)) { AppUpdateStatus() } } } }
            }
            instrumentation.waitForIdleSync()
            var control = requireNotNull(waitForText("Güncellemeleri kontrol et")) { "Update check button not visible" }
            while (!control.isClickable && control.parent != null) control = control.parent
            assertTrue(control.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            assertNotNull("Successful manual check was not shown", waitForText("Güncel sürümü kullanıyorsun."))
            assertNotNull(waitForText("Sürüm ${com.pusula.app.BuildConfig.VERSION_NAME}"))
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }
}
