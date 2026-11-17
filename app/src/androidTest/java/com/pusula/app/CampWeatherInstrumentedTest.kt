package com.pusula.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CampWeatherInstrumentedTest {
    private fun fixture(): JSONObject {
        val midnight = Instant.parse("2026-11-12T21:00:00Z").epochSecond
        return JSONObject().put("current_units", JSONObject().put("temperature_2m", "°C").put("wind_speed_10m", "km/h").put("precipitation", "mm"))
            .put("current", JSONObject().put("time", midnight + 3600).put("temperature_2m", 8.5).put("apparent_temperature", JSONObject.NULL)
                .put("precipitation", 0.4).put("wind_speed_10m", 15.0).put("weather_code", 61).put("is_day", 0))
            .put("daily_units", JSONObject().put("temperature_2m_min", "°C").put("temperature_2m_max", "°C")
                .put("precipitation_probability_max", "%").put("wind_speed_10m_max", "km/h"))
            .put("daily", JSONObject().put("time", JSONArray(listOf(midnight, midnight + 86400, midnight + 172800)))
                .put("weather_code", JSONArray(listOf(61, 2, 0))).put("temperature_2m_min", JSONArray(listOf(4.0, 5.0, 6.0)))
                .put("temperature_2m_max", JSONArray(listOf(12.0, 13.0, 14.0))).put("precipitation_probability_max", JSONArray(listOf(80, 20, 0)))
                .put("wind_speed_10m_max", JSONArray(listOf(25.0, 15.0, 10.0))))
    }
    @Test fun parsesForecastWithIstanbulMidnightAndMissingOptionalMetric() {
        val parsed = parseCampWeather(fixture().toString())
        assertEquals(8.5, parsed.current.temperature, .01); assertNull(parsed.current.apparentTemperature)
        assertFalse(parsed.current.isDay); assertEquals(LocalDate.of(2026, 11, 13), parsed.days.first().date)
        assertEquals(3, parsed.days.size); assertEquals(80, parsed.days.first().rainProbability)
    }
    @Test fun missingCurrentTemperatureIsRejectedInsteadOfShowingZero() {
        val json = fixture(); json.getJSONObject("current").put("temperature_2m", JSONObject.NULL)
        assertTrue(runCatching { parseCampWeather(json.toString()) }.isFailure)
    }
    @Test fun differentUnitsAreRejectedInsteadOfBeingMislabelledAsCelsius() {
        val json = fixture(); json.getJSONObject("current_units").put("temperature_2m", "°F")
        assertTrue(runCatching { parseCampWeather(json.toString()) }.isFailure)
    }
    @Test fun mismatchedDailyArraysAreRejectedInsteadOfMixingForecastDays() {
        val json = fixture(); json.getJSONObject("daily").put("weather_code", JSONArray(listOf(0)))
        assertTrue(runCatching { parseCampWeather(json.toString()) }.isFailure)
    }
    @Test fun nullProbabilityIsNotTurnedIntoZeroPercent() {
        val json = fixture(); json.getJSONObject("daily").getJSONArray("precipitation_probability_max").put(0, JSONObject.NULL)
        assertNull(parseCampWeather(json.toString()).days.first().rainProbability)
    }
    @Test fun loadsLiveOpenMeteoForecastWhenExplicitlyRequested(): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveWeatherProbe") == "true")
        val weather = CampWeatherStore().load(WeatherLocation(40.63, 30.13))
        assertEquals(3, weather.days.size)
        assertTrue(weather.current.temperature.isFinite())
        android.util.Log.i("PusulaWeatherLive", "Open-Meteo: ${weather.days.size} days, code=${weather.current.code}, time=${weather.current.time}")
    }
}
