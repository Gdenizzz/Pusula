package com.pusula.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OverpassCampsInstrumentedTest {
    @Test fun parsesOverpassNodesWaysRelationsAndRejectsPartialResponses() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val index = ProvinceIndex(context.assets.open("turkey_provinces.geojson").bufferedReader().use { it.readText() })
        val data = """{"elements":[
          {"type":"node","id":1,"lat":40.75,"lon":29.95,"tags":{"tourism":"camp_site","name":"Örnek Alan","toilets":"yes"}},
          {"type":"way","id":2,"center":{"lat":40.75,"lon":29.95},"tags":{"tourism":"camp_site","name":"İkinci Alan"}},
          {"type":"relation","id":3,"center":{"lat":40.75,"lon":29.95},"tags":{"tourism":"caravan_site","name":"Karavan Alanı"}},
          {"type":"node","id":4,"lat":40.75,"lon":29.95,"tags":{"tourism":"camp_site"}},
          {"type":"node","id":5,"lat":0,"lon":0,"tags":{"tourism":"camp_site","name":"Dışarıda"}}
        ]}"""
        val camps = parseOverpassCamps(data, index)
        assertEquals(3, camps.size)
        assertEquals(setOf("Kocaeli"), camps.map { it.city }.toSet())
        assertEquals(setOf("node/1", "way/2", "relation/3"), camps.map { it.id }.toSet())
        assertTrue(camps.first().facilities.contains("WC: Var"))
        try { parseOverpassCamps("""{"remark":"runtime error","elements":[]}""", index); fail("Partial response accepted") } catch (_: IllegalStateException) { }
    }
    @Test fun polygonHolesAndMultiPolygonsAreRespected() {
        val index = ProvinceIndex("""{"features":[{"properties":{"shapeName":"Test"},"geometry":{"type":"MultiPolygon","coordinates":[[[[0,0],[5,0],[5,5],[0,5],[0,0]],[[1,1],[2,1],[2,2],[1,2],[1,1]]],[[[10,10],[12,10],[12,12],[10,12],[10,10]]]]}}]}""")
        assertEquals("Test", index.cityAt(3.0, 3.0)); assertNull(index.cityAt(1.5, 1.5)); assertEquals("Test", index.cityAt(11.0, 11.0))
    }
}
