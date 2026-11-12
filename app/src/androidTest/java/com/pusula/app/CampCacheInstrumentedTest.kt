package com.pusula.app

import android.content.ContextWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class CampCacheInstrumentedTest {
    private val data = """{"elements":[{"type":"node","id":81234,"lat":40.75,"lon":29.95,"tags":{"tourism":"camp_site","name":"Test Alanı"}}]}"""
    @Test fun cacheSurvivesProcessRestartAndFailedRefreshAndLimitsRepeatedRequests() = runBlocking {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(target.cacheDir, "camp-cache-test-${UUID.randomUUID()}").apply { mkdirs() }
        val context = object : ContextWrapper(target) { override fun getFilesDir(): File = directory }
        try {
            var calls = 0
            val first = CampDataStore { calls++; data }
            val snapshot = first.load(context)
            assertEquals(1, snapshot.camps.size); assertEquals("node/81234", snapshot.camps.single().id)
            assertEquals(snapshot, first.load(context)); assertEquals(1, calls)
            try { first.load(context, true); fail("Repeated request was not limited") } catch (_: IllegalStateException) { }
            assertEquals(1, calls)
            val offline = CampDataStore { throw java.io.IOException("offline test") }
            assertEquals(snapshot, offline.cached(context))
            try { offline.load(context, true); fail("Offline refresh succeeded") } catch (_: java.io.IOException) { }
            assertEquals(snapshot, CampDataStore { error("No fetch needed") }.cached(context))
            val partial = CampDataStore { """{"remark":"timeout","elements":[]}""" }
            try { partial.load(context, true); fail("Partial response cached") } catch (_: IllegalStateException) { }
            assertEquals(snapshot, CampDataStore { error("No fetch needed") }.cached(context))
        } finally {
            File(directory, "overpass-camps-v1.json").delete()
            File(directory, "overpass-camps-v1.json.bak").delete()
            directory.delete()
        }
    }
}
