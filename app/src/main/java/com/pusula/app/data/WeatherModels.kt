package com.pusula.app.data

import java.time.LocalDate

data class WeatherLocation(val latitude: Double, val longitude: Double) {
    init { require(latitude.isFinite() && latitude in -90.0..90.0 && longitude.isFinite() && longitude in -180.0..180.0) }
}

fun weatherLocation(camp: Campsite): WeatherLocation? {
    val lat = camp.latitude ?: return null
    val lon = camp.longitude ?: return null
    return if (lat.isFinite() && lat in -90.0..90.0 && lon.isFinite() && lon in -180.0..180.0) WeatherLocation(lat, lon) else null
}

enum class WeatherKind { CLEAR, CLOUD, FOG, RAIN, SNOW, STORM, UNKNOWN }
data class WeatherCondition(val title: String, val kind: WeatherKind)
fun weatherCondition(code: Int): WeatherCondition = when (code) {
    0 -> WeatherCondition("Açık", WeatherKind.CLEAR)
    1 -> WeatherCondition("Çoğunlukla açık", WeatherKind.CLEAR)
    2 -> WeatherCondition("Parçalı bulutlu", WeatherKind.CLOUD)
    3 -> WeatherCondition("Kapalı", WeatherKind.CLOUD)
    45, 48 -> WeatherCondition("Sisli", WeatherKind.FOG)
    51, 53, 55 -> WeatherCondition("Çisenti", WeatherKind.RAIN)
    56, 57 -> WeatherCondition("Dondurucu çisenti", WeatherKind.RAIN)
    61, 63, 65 -> WeatherCondition("Yağmurlu", WeatherKind.RAIN)
    66, 67 -> WeatherCondition("Dondurucu yağmur", WeatherKind.RAIN)
    71, 73, 75, 77 -> WeatherCondition("Kar yağışlı", WeatherKind.SNOW)
    80, 81, 82 -> WeatherCondition("Sağanak yağışlı", WeatherKind.RAIN)
    85, 86 -> WeatherCondition("Kar sağanağı", WeatherKind.SNOW)
    95 -> WeatherCondition("Gök gürültülü sağanak", WeatherKind.STORM)
    96, 99 -> WeatherCondition("Gök gürültülü, dolu yağışlı", WeatherKind.STORM)
    else -> WeatherCondition("Hava koşulu belirtilmemiş", WeatherKind.UNKNOWN)
}

data class CurrentCampWeather(
    val temperature: Double, val apparentTemperature: Double?, val precipitation: Double?,
    val windSpeed: Double?, val code: Int, val isDay: Boolean, val time: Long
)
data class CampWeatherDay(
    val date: LocalDate, val code: Int, val minimum: Double?, val maximum: Double?,
    val rainProbability: Int?, val windSpeed: Double?
)
data class CampWeather(val current: CurrentCampWeather, val days: List<CampWeatherDay>)
