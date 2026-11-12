package com.pusula.app.data

data class OsmCamp(val type: String, val number: Long, val lat: Double, val lon: Double, val tags: Map<String, String>)

private val facilityLabels = linkedMapOf("toilets" to "WC", "shower" to "Duş", "drinking_water" to "İçme suyu", "electricity" to "Elektrik", "internet_access" to "İnternet", "waste_disposal" to "Atık noktası", "caravans" to "Karavan", "tents" to "Çadır")
private fun Map<String, String>.contact(key: String) = this[key]?.takeIf { it.isNotBlank() } ?: this["contact:$key"].orEmpty()

/** Scores completeness, never popularity or a customer rating. Aliases count only once. */
fun campCompleteness(tags: Map<String, String>): Int =
    listOf("addr:street", "addr:housenumber", "addr:city", "addr:postcode", "addr:full").count { !tags[it].isNullOrBlank() } * 2 +
        (if (tags.contact("website").isNotBlank()) 4 else 0) + (if (tags.contact("phone").isNotBlank()) 3 else 0) +
        facilityLabels.keys.count { !tags[it].isNullOrBlank() && tags[it] != "unknown" } +
        listOf("opening_hours", "fee", "description", "operator").count { !tags[it].isNullOrBlank() }

fun namedOsmCamps(records: List<OsmCamp>, provinceAt: (Double, Double) -> String?): List<Campsite> = records.mapNotNull { record ->
    val tags = record.tags
    val name = (tags["name:tr"] ?: tags["name"]).orEmpty().trim()
    if (name.isBlank() || record.type !in setOf("node", "way", "relation") || record.number <= 0 ||
        !record.lat.isFinite() || !record.lon.isFinite() || record.lat !in -90.0..90.0 || record.lon !in -180.0..180.0 ||
        tags["tourism"] !in setOf("camp_site", "caravan_site") || tags["access"] in setOf("no", "private") ||
        tags["disused"] == "yes" || tags["abandoned"] == "yes") return@mapNotNull null
    val city = provinceAt(record.lat, record.lon) ?: return@mapNotNull null
    val id = "${record.type}/${record.number}"
    val facilities = facilityLabels.mapNotNull { (key, label) -> tags[key]?.takeIf { it.isNotBlank() && it != "unknown" }?.let { value ->
        "$label: ${when (value) { "yes" -> "Var"; "no" -> "Yok"; "wlan" -> "Wi-Fi"; else -> value }}"
    } }.joinToString(" · ").ifEmpty { "Olanak bilgisi kaynakta belirtilmemiş." }
    val categories = buildList {
        if (tags["beach"] == "yes" || tags["natural"] == "beach" || tags["camp_site:beach"] == "yes") add("Deniz")
        if (tags["lakeside"] == "yes" || tags["water"] == "lake") add("Göl")
        if (tags["wood"] == "yes" || tags["landcover"] == "forest") add("Orman")
        add("Doğa")
        if (facilityLabels.keys.any { tags[it] in setOf("yes", "wlan") }) add("Tesis")
    }.joinToString(" · ")
    Campsite(name, city, tags["description:tr"] ?: tags["description"] ?: "OpenStreetMap'te kayıtlı kamp alanı.", facilities,
        "https://www.openstreetmap.org/$id", "$name $city", categories,
        "Adres, iletişim ve olanak bilgilerinin doluluğuna göre seçilir; kullanıcı puanı değildir.", id, record.lat, record.lon,
        campCompleteness(tags), tags["addr:full"] ?: listOfNotNull(tags["addr:street"], tags["addr:housenumber"], tags["addr:suburb"], tags["addr:city"]).joinToString(" "),
        tags.contact("phone"), photoUrl(tags.contact("website")), listOfNotNull(tags["image"]?.let(::photoUrl)))
}.distinctBy { it.id }

fun selectFeaturedCamps(camps: List<Campsite>): List<Campsite> = camps.groupBy { it.city }.toSortedMap().values.flatMap { city ->
    city.sortedWith(compareByDescending<Campsite> { it.completeness }.thenBy { it.id }).take(5)
}

/** Ray casting; ring coordinates are longitude, latitude. Holes are handled by ProvinceIndex. */
fun pointInRing(lat: Double, lon: Double, ring: List<Pair<Double, Double>>): Boolean {
    var inside = false
    var j = ring.lastIndex
    for (i in ring.indices) {
        val (x, y) = ring[i]; val (px, py) = ring[j]
        if ((y > lat) != (py > lat) && lon < (px - x) * (lat - y) / (py - y) + x) inside = !inside
        j = i
    }
    return inside
}
