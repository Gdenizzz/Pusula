package com.pusula.app

import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import com.pusula.app.presentation.*
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.*
import org.junit.Test

class LocalWeatherInstrumentedTest {
    @Test fun forecastUsesTheDeviceAreaAndNeverTheSelectedCamp() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val device = WeatherLocation(40.63, 30.13)
            var requested: WeatherLocation? = null
            val vm = LocalWeatherViewModel(DeviceWeatherLocationSource { device }, { place, _ -> requested = place; PreviewFixtures.weather })
            val store = ViewModelStore().apply { put("weather", vm) }
            try { vm.refresh(); assertEquals(device, requested); assertEquals(PreviewFixtures.weather, vm.state.value.weather); assertFalse(vm.state.value.loading) }
            finally { store.clear() }
        }
    }
    @Test fun failedLocationAfterMovingNeverKeepsThePreviousForecast() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            var locationAvailable = true
            var fetches = 0
            val vm = LocalWeatherViewModel(DeviceWeatherLocationSource {
                check(locationAvailable) { "Konum alınamadı" }; WeatherLocation(40.63, 30.13)
            }, { _, _ -> fetches++; PreviewFixtures.weather })
            val store = ViewModelStore().apply { put("weather", vm) }
            try {
                vm.refresh(); assertNotNull(vm.state.value.weather)
                locationAvailable = false; vm.refresh()
                assertNull(vm.state.value.weather); assertEquals("Konum alınamadı", vm.state.value.error); assertEquals(1, fetches)
            } finally { store.clear() }
        }
    }
    @Test fun leavingTheScreenCancelsLocationBeforeCallingTheWeatherApi() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            var cancelled = false; var fetched = false
            val vm = LocalWeatherViewModel(DeviceWeatherLocationSource {
                try { awaitCancellation() } finally { cancelled = true }
            }, { _, _ -> fetched = true; PreviewFixtures.weather })
            val store = ViewModelStore().apply { put("weather", vm) }
            try {
                vm.refresh(); assertTrue(vm.state.value.loading)
                vm.stop(); assertTrue(cancelled); assertFalse(fetched); assertEquals(LocalWeatherState(), vm.state.value)
            } finally { store.clear() }
        }
    }
    @Test fun forecastFailureIsRetryableAndDoesNotRemainLoading() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            var online = false
            val vm = LocalWeatherViewModel(DeviceWeatherLocationSource { WeatherLocation(40.63, 30.13) }, { _, _ ->
                if (!online) throw java.io.IOException("offline"); PreviewFixtures.weather
            })
            val store = ViewModelStore().apply { put("weather", vm) }
            try {
                vm.refresh(); assertNotNull(vm.state.value.error); assertFalse(vm.state.value.loading)
                online = true; vm.refresh(); assertNull(vm.state.value.error); assertNotNull(vm.state.value.weather)
            } finally { store.clear() }
        }
    }
}
