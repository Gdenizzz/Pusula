package com.pusula.app.data

import org.junit.Assert.*
import org.junit.Test

class CampSelectionTest {
    private fun raw(id: Long, tags: Map<String, String> = emptyMap(), lat: Double = 40.0) = OsmCamp("node", id, lat, 30.0, mapOf("tourism" to "camp_site", "name" to "Alan $id") + tags)
    @Test fun unnamedInvalidAndRestrictedCampsAreNotShown() {
        val camps = namedOsmCamps(listOf(raw(1), raw(2, mapOf("name" to " ")), raw(3, mapOf("access" to "private")), raw(4, lat = Double.NaN), raw(5, mapOf("disused" to "yes"))), { _, _ -> "Test" })
        assertEquals(listOf("node/1"), camps.map { it.id })
    }
    @Test fun eachCityHasAtMostFiveAndCompletenessWinsOverInputOrder() {
        val records = (1L..8).map { raw(it, if (it == 8L) mapOf("website" to "https://example.org", "phone" to "+90000", "addr:street" to "Yol", "shower" to "yes") else emptyMap()) }
        val all = namedOsmCamps(records) { _, _ -> "İl A" }
        val otherCity = all.first().copy(id = "node/9", city = "İl B")
        val featured = selectFeaturedCamps(all + otherCity)
        assertEquals(5, featured.count { it.city == "İl A" }); assertEquals(1, featured.count { it.city == "İl B" })
        assertEquals("node/8", featured.first().id)
        assertEquals(featured, selectFeaturedCamps((all + otherCity).reversed()))
    }
    @Test fun contactAliasesDoNotDoubleCountAndUnknownAmenitiesDoNotCount() {
        assertEquals(campCompleteness(mapOf("website" to "site", "phone" to "number")), campCompleteness(mapOf("website" to "site", "contact:website" to "same", "phone" to "number", "contact:phone" to "same")))
        assertEquals(0, campCompleteness(mapOf("shower" to "unknown")))
    }
    @Test fun turkishNameAndNodeWayCoordinatesKeepTheirStableIdentity() {
        val camp = namedOsmCamps(listOf(raw(4, mapOf("name:tr" to "Türkçe isim", "contact:phone" to "123", "image" to "javascript:alert(1)")).copy(type = "way"))) { _, _ -> "Test" }.single()
        assertEquals("way/4", camp.id); assertEquals("Türkçe isim", camp.name); assertEquals("123", camp.phone)
        assertTrue(camp.imageUrls.isEmpty()); assertEquals(40.0, camp.latitude!!, 0.0)
    }
    @Test fun unknownProvinceIsSkippedAndMissingFacilitiesAreNotInvented() {
        assertTrue(namedOsmCamps(listOf(raw(1))) { _, _ -> null }.isEmpty())
        val camp = namedOsmCamps(listOf(raw(1))) { _, _ -> "Test" }.single()
        assertEquals("Doğa", camp.category); assertTrue(camp.facilities.contains("belirtilmemiş")); assertNull(camp.website)
    }
    @Test fun ringContainsInteriorButNotExteriorPoints() {
        val ring = listOf(0.0 to 0.0, 2.0 to 0.0, 2.0 to 2.0, 0.0 to 2.0, 0.0 to 0.0)
        assertTrue(pointInRing(1.0, 1.0, ring)); assertFalse(pointInRing(3.0, 1.0, ring))
    }
}
