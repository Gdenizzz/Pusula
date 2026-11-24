package com.pusula.app.data

import kotlin.math.round

internal fun recentLocationAge(nowNanos: Long, fixNanos: Long): Boolean =
    fixNanos > 0 && nowNanos >= fixNanos && nowNanos - fixNanos <= 600_000_000_000L

// Weather needs an area, rather than an exact address. Never persist these coordinates.
internal fun approximateWeatherLocation(latitude: Double, longitude: Double): WeatherLocation =
    WeatherLocation(round(latitude * 100) / 100, round(longitude * 100) / 100)
