package com.pusula.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pusula.app.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class LocalWeatherState(val loading: Boolean = false, val weather: CampWeather? = null, val error: String? = null)

internal class LocalWeatherViewModel(
    private val locationSource: DeviceWeatherLocationSource,
    private val forecast: suspend (WeatherLocation, Boolean) -> CampWeather = { location, _ -> loadDeviceWeather(location) }
) : ViewModel() {
    private val mutableState = MutableStateFlow(LocalWeatherState())
    val state = mutableState.asStateFlow()
    private var work: Job? = null
    fun refresh(force: Boolean = false) {
        if (work?.isActive == true) return
        // Clear the previous place before locating again; a failed fix cannot show another place's weather.
        mutableState.value = LocalWeatherState(loading = true)
        work = viewModelScope.launch {
            try {
                val location = locationSource.locate()
                mutableState.value = LocalWeatherState(weather = forecast(location, force))
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                mutableState.value = LocalWeatherState(error = if (error is IllegalStateException || error is SecurityException)
                    error.message ?: "Konum izni gerekiyor." else "Hava durumu alınamadı. İnternetini kontrol edip yeniden dene.")
            }
        }
    }
    fun stop() { work?.cancel(); work = null; mutableState.value = LocalWeatherState() }
}
