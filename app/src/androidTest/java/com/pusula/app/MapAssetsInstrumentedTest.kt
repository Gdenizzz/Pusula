package com.pusula.app

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.LocalPreferences
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

@RunWith(AndroidJUnit4::class)
class MapAssetsInstrumentedTest {
    @Test fun streamedMapLoadsAllRecordsWithoutBlockingTheMainThread() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val fixture = (1..405).map { com.pusula.app.data.Campsite("Test alan $it", "Test il", "", "WC", "", "", "Doğa", "", "node/$it", 40.0, 30.0) }
        val loader = campAssetLoader(context, com.pusula.app.data.mapCampsJson(fixture))
        val ready = CountDownLatch(1)
        val campCount = AtomicInteger(); val provinceCount = AtomicInteger()
        val maxDelay = AtomicLong(); val handler = Handler(Looper.getMainLooper())
        var lastBeat = android.os.SystemClock.uptimeMillis()
        val heartbeat = object : Runnable {
            override fun run() {
                val now = android.os.SystemClock.uptimeMillis()
                maxDelay.updateAndGet { maxOf(it, now - lastBeat) }
                lastBeat = now; handler.postDelayed(this, 100)
            }
        }
        lateinit var web: WebView
        handler.post(heartbeat)
        try {
            instrumentation.runOnMainSync {
                web = WebView(context)
                web.settings.javaScriptEnabled = true
                web.settings.allowFileAccess = false
                web.settings.allowContentAccess = false
                web.webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest): WebResourceResponse? {
                        val local = loader.shouldInterceptRequest(request.url)
                        return local ?: WebResourceResponse("image/png", null, ByteArrayInputStream(byteArrayOf()))
                    }
                }
                web.addJavascriptInterface(object {
                    @JavascriptInterface fun ready(camps: Int, provinces: Int) {
                        campCount.set(camps); provinceCount.set(provinces); ready.countDown()
                    }
                }, "PusulaCamp")
                web.layout(0, 0, 1080, 600)
                web.loadUrl(CAMP_MAP_URL)
            }
            assertTrue("Map did not signal ready", ready.await(40, TimeUnit.SECONDS))
            instrumentation.runOnMainSync { /* flush the final heartbeat */ }
            assertEquals(405, campCount.get()); assertEquals(81, provinceCount.get())
            assertTrue("Main thread blocked for ${maxDelay.get()}ms", maxDelay.get() < 4500)
            android.util.Log.i("PusulaMapTest", "ready=405/81 maxMainDelayMs=${maxDelay.get()}")
        } finally {
            handler.removeCallbacks(heartbeat)
            instrumentation.runOnMainSync { runCatching { web }.getOrNull()?.let { it.removeJavascriptInterface("PusulaCamp"); it.destroy() } }
        }
    }

    @Test fun favoritesRemainSeparateAcrossAccountsAndSurviveReload() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefix = "test-favorites-${UUID.randomUUID()}"
        val first = LocalPreferences(context, "$prefix-a")
        val second = LocalPreferences(context, "$prefix-b")
        try {
            first.saveFavorites(setOf("node/one"))
            second.saveFavorites(setOf("node/two"))
            assertEquals(setOf("node/one"), LocalPreferences(context, "$prefix-a").loadFavorites())
            assertEquals(setOf("node/two"), LocalPreferences(context, "$prefix-b").loadFavorites())
            first.saveFavorites(emptySet())
            assertEquals(setOf("node/two"), second.loadFavorites())
        } finally {
            context.getSharedPreferences("pusula_preferences", 0).edit()
                .remove("favorite_camps_${prefix}-a").remove("favorite_camps_${prefix}-b").commit()
        }
    }
}
