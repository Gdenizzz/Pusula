package com.pusula.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Explicit opt-in smoke test. Normal test runs never query the public service. */
@RunWith(AndroidJUnit4::class)
class LiveOverpassInstrumentedTest {
    @Test fun loadsCampFeedFromExistingPusulaServer(): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveCampProbe") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val snapshot = MapCampRepository.load(context)
        assertTrue(snapshot.allCamps.isNotEmpty()); assertTrue(snapshot.camps.isNotEmpty())
        assertTrue(snapshot.camps.size <= 405)
        assertTrue(snapshot.camps.groupBy { it.city }.all { (_, city) -> city.size <= 5 })
        assertTrue(snapshot.allCamps.all { it.name.isNotBlank() && it.sourceUrl.startsWith("https://www.openstreetmap.org/") })
        assertEquals(snapshot, MapCampRepository.cached(context))
        android.util.Log.i("PusulaCampLive", "source=Overpass all=${snapshot.allCamps.size} selected=${snapshot.camps.size} cities=${snapshot.camps.map { it.city }.distinct().size}")
    }
}
