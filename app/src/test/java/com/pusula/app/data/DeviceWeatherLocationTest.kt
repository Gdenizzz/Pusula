package com.pusula.app.data

import org.junit.Assert.*
import org.junit.Test

class DeviceWeatherLocationTest {
    @Test fun freshAndBoundaryFixesAreAllowed() {
        assertTrue(recentLocationAge(700_000_000_000L, 699_000_000_000L))
        assertTrue(recentLocationAge(700_000_000_000L, 100_000_000_000L))
    }
    @Test fun staleFutureAndUnknownFixesAreRejected() {
        assertFalse(recentLocationAge(700_000_000_001L, 100_000_000_000L))
        assertFalse(recentLocationAge(100L, 101L))
        assertFalse(recentLocationAge(100L, 0L))
    }
    @Test fun coordinatesAreReducedBeforeWeatherRequest() {
        assertEquals(WeatherLocation(40.63, 30.13), approximateWeatherLocation(40.63451, 30.12999))
        assertEquals(WeatherLocation(-40.63, -30.13), approximateWeatherLocation(-40.63451, -30.12999))
    }
    @Test(expected = IllegalArgumentException::class) fun invalidFixCannotBecomeAWeatherRequest() {
        approximateWeatherLocation(Double.NaN, 30.0)
    }
}
