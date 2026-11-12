package com.pusula.app.data

import android.content.Context
import android.util.AtomicFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import com.pusula.app.BuildConfig

internal const val OVERPASS_ENDPOINT = "https://maps.mail.ru/osm/tools/overpass/api/interpreter"
private const val MAX_BYTES = 4 * 1024 * 1024
internal const val CAMP_CACHE_TTL = 24 * 60 * 60 * 1000L

data class CampSnapshot(val allCamps: List<Campsite>, val camps: List<Campsite>, val fetchedAt: Long, val stale: Boolean = false)

internal class ProvinceIndex(json: String) {
    private data class Polygon(val city: String, val rings: List<List<Pair<Double, Double>>>) {
        val minX = rings.first().minOf { it.first }; val maxX = rings.first().maxOf { it.first }
        val minY = rings.first().minOf { it.second }; val maxY = rings.first().maxOf { it.second }
        fun contains(lat: Double, lon: Double) = lon in minX..maxX && lat in minY..maxY && pointInRing(lat, lon, rings.first()) && rings.drop(1).none { pointInRing(lat, lon, it) }
    }
    private val polygons = buildList {
        val features = JSONObject(json).getJSONArray("features")
        for (i in 0 until features.length()) {
            val feature = features.getJSONObject(i); val geometry = feature.getJSONObject("geometry")
            val coordinates = geometry.getJSONArray("coordinates")
            val parts = if (geometry.getString("type") == "MultiPolygon") (0 until coordinates.length()).map { coordinates.getJSONArray(it) } else listOf(coordinates)
            for (part in parts) {
                val rings = (0 until part.length()).map { r -> val ring = part.getJSONArray(r)
                    (0 until ring.length()).map { p -> val point = ring.getJSONArray(p); point.getDouble(0) to point.getDouble(1) }
                }
                add(Polygon(feature.getJSONObject("properties").getString("shapeName"), rings))
            }
        }
    }
    fun cityAt(lat: Double, lon: Double): String? = polygons.firstOrNull { it.contains(lat, lon) }?.city
}

internal fun parseOverpassCamps(text: String, index: ProvinceIndex): List<Campsite> {
    val root = JSONObject(text)
    check(root.optString("remark").isBlank()) { "Kamp servisi sorguyu tamamlayamadı. Daha sonra yeniden dene." }
    val elements = root.getJSONArray("elements")
    val records = (0 until elements.length()).mapNotNull { i ->
        val row = elements.optJSONObject(i) ?: return@mapNotNull null
        val tags = row.optJSONObject("tags") ?: return@mapNotNull null
        val center = row.optJSONObject("center") ?: row
        OsmCamp(row.optString("type"), row.optLong("id"), center.optDouble("lat", Double.NaN), center.optDouble("lon", Double.NaN),
            tags.keys().asSequence().associateWith { tags.optString(it) })
    }
    return namedOsmCamps(records, index::cityAt)
}

internal fun mapCampsJson(camps: List<Campsite>): ByteArray = JSONArray().apply {
    camps.forEach { put(JSONObject().put("id", it.id).put("name", it.name).put("city", it.city).put("lat", it.latitude).put("lon", it.longitude).put("facilities", it.facilities)) }
}.toString().toByteArray(Charsets.UTF_8)

/** One provider, persistent cache of that provider only; no bundled camp catalog or fallback API. */
internal class CampDataStore(private val fetch: () -> String = ::fetchCampFeed) {
    private val mutex = Mutex()
    private var memory: CampSnapshot? = null
    private var provinces: ProvinceIndex? = null
    private var lastAttempt: Long? = null
    private fun index(context: Context) = provinces ?: ProvinceIndex(context.assets.open("turkey_provinces.geojson").bufferedReader().use { it.readText() }).also { provinces = it }
    private fun cache(context: Context) = AtomicFile(File(context.filesDir, "overpass-camps-v1.json"))

    suspend fun cached(context: Context): CampSnapshot? = withContext(Dispatchers.IO) { mutex.withLock {
        memory ?: runCatching {
            val wrapper = JSONObject(cache(context).openRead().use { input ->
                check(cache(context).baseFile.length() <= MAX_BYTES + 1024)
                val bytes = input.readBytes()
                check(bytes.size <= MAX_BYTES + 1024); bytes.toString(Charsets.UTF_8)
            })
            check(wrapper.getInt("version") == 1 && wrapper.getString("provider") == OVERPASS_ENDPOINT)
            val time = wrapper.getLong("fetchedAt"); check(time > 0 && time <= System.currentTimeMillis() + 60_000)
            val all = parseOverpassCamps(wrapper.getJSONObject("response").toString(), index(context))
            CampSnapshot(all, selectFeaturedCamps(all), time, wrapper.getJSONObject("response").optJSONObject("pusula")?.optBoolean("stale") == true)
        }.getOrNull()?.also { memory = it }
    } }

    suspend fun load(context: Context, force: Boolean = false): CampSnapshot = withContext(Dispatchers.IO) { mutex.withLock {
        val now = System.currentTimeMillis()
        memory?.takeIf { !force && now - it.fetchedAt in 0 until CAMP_CACHE_TTL }?.let { return@withLock it }
        val elapsed = android.os.SystemClock.elapsedRealtime()
        check(lastAttempt?.let { elapsed - it >= 60_000 } != false) { "Kamp servisini yeniden sorgulamak için bir dakika bekle." }
        lastAttempt = elapsed
        val text = fetch()
        val all = parseOverpassCamps(text, index(context))
        check(all.isNotEmpty()) { "Servisten geçerli kamp alanı alınamadı. Son kayıtlar korunuyor." }
        val metadata = JSONObject(text).optJSONObject("pusula")
        val fetchedAt = metadata?.optLong("fetchedAt")?.takeIf { it > 0 && it <= System.currentTimeMillis() + 60_000 } ?: System.currentTimeMillis()
        val snapshot = CampSnapshot(all, selectFeaturedCamps(all), fetchedAt, metadata?.optBoolean("stale") == true)
        val file = cache(context)
        val wrapper = JSONObject().put("version", 1).put("provider", OVERPASS_ENDPOINT).put("fetchedAt", snapshot.fetchedAt).put("response", JSONObject(text))
        val stream = file.startWrite()
        try { stream.write(wrapper.toString().toByteArray(Charsets.UTF_8)); file.finishWrite(stream) }
        catch (error: Exception) { file.failWrite(stream); throw IllegalStateException("Kamp verisi kaydedilemedi. Depolama alanını kontrol et.", error) }
        memory = snapshot
        snapshot
    } }
}

internal fun fetchCampFeed(): String {
        val base = BuildConfig.ACCOUNT_API_URL.trimEnd('/')
        check(base.startsWith("https://") || (BuildConfig.DEBUG && base in setOf("http://10.0.2.2:8787", "http://127.0.0.1:8787", "http://localhost:8787"))) { "Pusula sunucu adresi yapılandırılmamış." }
        val connection = URL("$base/v1/camps?refresh=1").openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 15_000; connection.readTimeout = 90_000; connection.instanceFollowRedirects = false
            connection.setRequestProperty("User-Agent", "Pusula/0.1 (+https://github.com/Gdenizzz/Pusula)")
            connection.setRequestProperty("Accept", "application/json")
            val status = connection.responseCode
            if (status != 200) android.util.Log.w("PusulaCamps", "Pusula camps HTTP $status")
            check(status == 200) { if (status == 429) "Kamp servisi yoğun. Daha sonra yeniden dene." else "Kamp servisine ulaşılamadı. Daha sonra yeniden dene." }
            connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192)
                while (true) { val count = input.read(buffer); if (count < 0) break; check(output.size() + count <= MAX_BYTES) { "Kamp verisi beklenen boyutu aştı." }; output.write(buffer, 0, count) }
                output.toString("UTF-8")
            }
        } catch (e: java.io.IOException) { throw IllegalStateException("Kamp servisine bağlanılamadı. İnternet bağlantını kontrol edip yeniden dene.", e) }
        finally { connection.disconnect() }
}

object MapCampRepository {
    private val store = CampDataStore()
    suspend fun cached(context: Context) = store.cached(context)
    suspend fun load(context: Context, force: Boolean = false) = store.load(context, force)
}
