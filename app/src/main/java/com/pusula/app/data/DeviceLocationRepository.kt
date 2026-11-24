package com.pusula.app.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal fun interface DeviceWeatherLocationSource { suspend fun locate(): WeatherLocation }

internal class DeviceLocationRepository(context: Context) : DeviceWeatherLocationSource {
    private val app = context.applicationContext
    override suspend fun locate(): WeatherLocation = withContext(Dispatchers.Main.immediate) {
        check(app.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            "Hava durumu için yaklaşık konum izni gerekiyor."
        }
        val manager = app.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = manager.getProviders(true).filter { it == LocationManager.NETWORK_PROVIDER || it == "fused" }
        check(providers.isNotEmpty()) { "Konum hizmeti kullanılamıyor. Telefonun konumunu ve konum doğruluğunu açıp yeniden dene." }
        fun Location.usable() = recentLocationAge(SystemClock.elapsedRealtimeNanos(), elapsedRealtimeNanos) &&
            latitude.isFinite() && latitude in -90.0..90.0 && longitude.isFinite() && longitude in -180.0..180.0
        val saved = providers.mapNotNull { manager.getLastKnownLocation(it) }.filter { it.usable() }
            .maxByOrNull { it.elapsedRealtimeNanos }
        val fix = saved ?: withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine<Location> { continuation ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (location.usable() && continuation.isActive) {
                            manager.removeUpdates(this)
                            continuation.resume(location)
                        }
                    }
                    @Deprecated("Legacy Android callback")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                continuation.invokeOnCancellation { manager.removeUpdates(listener) }
                try {
                    providers.forEach { manager.requestLocationUpdates(it, 0L, 0f, listener, Looper.getMainLooper()) }
                } catch (error: Exception) {
                    manager.removeUpdates(listener)
                    if (continuation.isActive) continuation.resumeWithException(error)
                }
            }
        }
        checkNotNull(fix) { "Konum alınamadı. Konum hizmetini ve internetini kontrol edip yeniden dene." }
        approximateWeatherLocation(fix.latitude, fix.longitude)
    }
}
