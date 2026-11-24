package com.pusula.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId

internal const val WEATHER_CACHE_TTL = 15 * 60 * 1000L
private val weatherZone = ZoneId.of("Europe/Istanbul")

/** Missing numbers stay missing; a missing temperature must never become a fake 0°C. */
private fun JSONObject.number(key: String, range: ClosedFloatingPointRange<Double>): Double? =
    if (isNull(key)) null else optDouble(key, Double.NaN).takeIf { it.isFinite() && it in range }
private fun JSONArray.number(index: Int, range: ClosedFloatingPointRange<Double>): Double? =
    if (isNull(index)) null else optDouble(index, Double.NaN).takeIf { it.isFinite() && it in range }

internal fun parseCampWeather(json: String): CampWeather {
    val root = JSONObject(json)
    check(!root.optBoolean("error")) { "Hava durumu servisi yanıtı geçersiz." }
    val units = root.getJSONObject("current_units")
    check(units.getString("temperature_2m") == "°C" && units.getString("wind_speed_10m") == "km/h" && units.getString("precipitation") == "mm")
    val current = root.getJSONObject("current")
    val temperature = checkNotNull(current.number("temperature_2m", -100.0..70.0))
    check(!current.isNull("weather_code") && current.optInt("is_day", -1) in 0..1)
    val now = CurrentCampWeather(temperature, current.number("apparent_temperature", -150.0..100.0),
        current.number("precipitation", 0.0..1000.0), current.number("wind_speed_10m", 0.0..450.0),
        current.getInt("weather_code"), current.getInt("is_day") == 1, current.getLong("time").also { check(it > 0) })
    val dailyUnits = root.getJSONObject("daily_units")
    check(dailyUnits.getString("temperature_2m_min") == "°C" && dailyUnits.getString("temperature_2m_max") == "°C" &&
        dailyUnits.getString("precipitation_probability_max") == "%" && dailyUnits.getString("wind_speed_10m_max") == "km/h")
    val daily = root.getJSONObject("daily")
    val fields = listOf("time", "weather_code", "temperature_2m_min", "temperature_2m_max", "precipitation_probability_max", "wind_speed_10m_max")
        .associateWith { daily.getJSONArray(it) }
    val count = fields.getValue("time").length()
    check(count in 1..16 && fields.values.all { it.length() == count })
    val days = (0 until minOf(count, 3)).map { i ->
        val time = fields.getValue("time").getLong(i).also { check(it > 0) }
        val low = fields.getValue("temperature_2m_min").number(i, -100.0..70.0)
        val high = fields.getValue("temperature_2m_max").number(i, -100.0..70.0)
        check(low == null || high == null || low <= high)
        CampWeatherDay(Instant.ofEpochSecond(time).atZone(weatherZone).toLocalDate(),
            if (fields.getValue("weather_code").isNull(i)) -1 else fields.getValue("weather_code").getInt(i),
            low, high, fields.getValue("precipitation_probability_max").number(i, 0.0..100.0)?.toInt(),
            fields.getValue("wind_speed_10m_max").number(i, 0.0..450.0))
    }
    check(days.zipWithNext().all { (a, b) -> b.date == a.date.plusDays(1) })
    return CampWeather(now, days)
}

internal fun weatherApiUrl(location: WeatherLocation) =
    "https://api.open-meteo.com/v1/forecast?latitude=${location.latitude}&longitude=${location.longitude}" +
        "&current=temperature_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m,is_day" +
        "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max" +
        "&forecast_days=3&timezone=Europe%2FIstanbul&timeformat=unixtime&temperature_unit=celsius&wind_speed_unit=kmh&precipitation_unit=mm"

private fun fetchCampWeather(location: WeatherLocation): CampWeather {
    val connection = URL(weatherApiUrl(location)).openConnection() as HttpURLConnection
    return try {
        connection.connectTimeout = 10_000; connection.readTimeout = 10_000; connection.instanceFollowRedirects = false
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("User-Agent", "Pusula/0.1 (+https://github.com/Gdenizzz/Pusula)")
        check(connection.responseCode == 200) { "Hava durumu servisine şu anda ulaşılamıyor." }
        val bytes = connection.inputStream.use { it.readBytesLimited(256 * 1024) }
        parseCampWeather(bytes.toString(Charsets.UTF_8))
    } finally { connection.disconnect() }
}

private fun java.io.InputStream.readBytesLimited(maximum: Int): ByteArray {
    val output = java.io.ByteArrayOutputStream(); val buffer = ByteArray(4096)
    while (true) {
        val count = read(buffer); if (count < 0) break
        check(output.size() + count <= maximum) { "Hava durumu yanıtı beklenen boyutu aştı." }
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}

/** Public campsite coordinates only. No user position, account token, or new server is involved. */
internal class CampWeatherStore(
    private val fetch: (WeatherLocation) -> CampWeather = ::fetchCampWeather,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000 }
) {
    private data class Saved(val weather: CampWeather, val at: Long)
    private val mutex = Mutex()
    private val memory = linkedMapOf<WeatherLocation, Saved>()
    suspend fun cached(location: WeatherLocation): CampWeather? = mutex.withLock { memory[location]?.weather }
    suspend fun load(location: WeatherLocation, force: Boolean = false): CampWeather = withContext(Dispatchers.IO) {
        mutex.withLock {
            memory[location]?.takeIf { !force && clock() - it.at in 0 until WEATHER_CACHE_TTL }?.let { return@withLock it.weather }
            val weather = fetch(location)
            currentCoroutineContext().ensureActive()
            memory.remove(location); memory[location] = Saved(weather, clock())
            if (memory.size > 24) memory.remove(memory.keys.first())
            weather
        }
    }
}

internal object CampWeatherRepository {
    private val store = CampWeatherStore()
    suspend fun cached(location: WeatherLocation) = store.cached(location)
    suspend fun load(location: WeatherLocation, force: Boolean = false) = store.load(location, force)
}

// Device coordinates never enter the public campsite cache.
internal suspend fun loadDeviceWeather(location: WeatherLocation): CampWeather = withContext(Dispatchers.IO) {
    val result = fetchCampWeather(location)
    currentCoroutineContext().ensureActive()
    result
}
