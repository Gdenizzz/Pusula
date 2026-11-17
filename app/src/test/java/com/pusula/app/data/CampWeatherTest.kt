package com.pusula.app.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class CampWeatherTest {
    private val sample = CampWeather(CurrentCampWeather(12.0, null, 0.0, 5.0, 0, true, 1L), emptyList())
    private fun camp(lat: Double?, lon: Double?) = Campsite("Kamp", "İl", "", "", "", "", "", "", latitude = lat, longitude = lon)

    @Test fun missingOrInvalidCoordinatesDoNotUseAnUnrelatedCity() {
        assertNull(weatherLocation(camp(null, 30.0)))
        assertNull(weatherLocation(camp(40.0, null)))
        assertNull(weatherLocation(camp(Double.NaN, 30.0)))
        assertNull(weatherLocation(camp(91.0, 30.0)))
        assertNull(weatherLocation(camp(40.0, Double.POSITIVE_INFINITY)))
        assertEquals(WeatherLocation(40.12, 30.34), weatherLocation(camp(40.12, 30.34)))
    }
    @Test fun freezingRainSnowAndThunderRemainDifferentConditions() {
        assertEquals("Dondurucu yağmur", weatherCondition(67).title)
        assertEquals(WeatherKind.SNOW, weatherCondition(86).kind)
        assertEquals(WeatherKind.STORM, weatherCondition(99).kind)
        assertEquals(WeatherKind.UNKNOWN, weatherCondition(1234).kind)
    }
    @Test fun cacheIsSeparatedByCampsiteAndExpiresAfterFifteenMinutes(): Unit = runBlocking {
        var time = 0L; var requests = 0
        val store = CampWeatherStore(fetch = { requests++; sample }, clock = { time })
        val first = WeatherLocation(40.0, 30.0); val second = WeatherLocation(41.0, 29.0)
        store.load(first); store.load(first)
        assertEquals(1, requests); assertNull(store.cached(second))
        store.load(second); assertEquals(2, requests)
        time = WEATHER_CACHE_TTL
        store.load(first); assertEquals(3, requests)
    }
    @Test fun failedRefreshPreservesOnlyThatLocationsLastSuccessfulForecast(): Unit = runBlocking {
        var fail = false
        val store = CampWeatherStore(fetch = { if (fail) error("offline") else sample })
        val location = WeatherLocation(40.0, 30.0)
        store.load(location); fail = true
        assertTrue(runCatching { store.load(location, force = true) }.isFailure)
        assertEquals(sample, store.cached(location))
        assertNull(store.cached(WeatherLocation(41.0, 29.0)))
    }
    @Test fun cancellationNeverBecomesACachedForecast(): Unit = runBlocking {
        val store = CampWeatherStore(fetch = { throw CancellationException("screen closed") })
        val location = WeatherLocation(40.0, 30.0)
        assertTrue(runCatching { store.load(location) }.exceptionOrNull() is CancellationException)
        assertNull(store.cached(location))
    }
    @Test fun requestUsesCampsiteCoordinatesAndExplicitTurkishTimeAndMetricUnits() {
        val url = weatherApiUrl(WeatherLocation(40.12, 30.34))
        assertTrue(url.startsWith("https://api.open-meteo.com/v1/forecast?latitude=40.12&longitude=30.34&"))
        assertTrue(url.contains("timezone=Europe%2FIstanbul")); assertTrue(url.contains("forecast_days=3"))
        assertTrue(url.contains("temperature_unit=celsius")); assertTrue(url.contains("wind_speed_unit=kmh"))
    }
}
