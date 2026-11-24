package com.pusula.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class DeviceLocationInstrumentedTest {
    @Test fun deniedPermissionNeverReturnsAnotherLocationsCoordinates() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assumeTrue(context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED)
        val error = runCatching { runBlocking { DeviceLocationRepository(context).locate() } }.exceptionOrNull()
        assertTrue(error is IllegalStateException)
        assertTrue(error?.message.orEmpty().contains("konum izni"))
    }
    @Suppress("DEPRECATION")
    @Test fun allowedApproximateLocationUsesARealAndroidLocationProvider(): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("nativeLocationProbe") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(PackageManager.PERMISSION_GRANTED, context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION))
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        try {
            manager.addTestProvider(LocationManager.NETWORK_PROVIDER, false, false, false, false, false, false, false, Criteria.POWER_LOW, Criteria.ACCURACY_COARSE)
            manager.setTestProviderEnabled(LocationManager.NETWORK_PROVIDER, true)
            val fix = Location(LocationManager.NETWORK_PROVIDER).apply {
                latitude = 40.63451; longitude = 30.12999; accuracy = 2000f
                time = System.currentTimeMillis(); elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
            }
            manager.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, fix)
            val place = DeviceLocationRepository(context).locate()
            assertEquals(40.63, place.latitude, 0.08)
            assertEquals(30.13, place.longitude, 0.08)
            assertEquals(place, approximateWeatherLocation(place.latitude, place.longitude))
        } finally {
            manager.removeTestProvider(LocationManager.NETWORK_PROVIDER)
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
