package com.pusula.app.ui.weather

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.*
import com.pusula.app.PreviewFixtures
import com.pusula.app.WeatherSymbol
import com.pusula.app.weatherNumber
import com.pusula.app.data.DeviceLocationRepository
import com.pusula.app.data.weatherCondition
import com.pusula.app.presentation.*

@Composable internal fun LocalWeatherIndicator() {
    if (LocalInspectionMode.current) { WeatherIndicatorContent(LocalWeatherState(weather = PreviewFixtures.weather), true, {}); return }
    val context = LocalContext.current
    val owner = context as? ComponentActivity ?: return
    val vm = remember(owner) {
        ViewModelProvider(owner, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(LocalWeatherViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return LocalWeatherViewModel(DeviceLocationRepository(context.applicationContext)) as T
            }
        })[LocalWeatherViewModel::class.java]
    }
    fun allowed() = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    var permission by remember { mutableStateOf(allowed()) }
    var showDetails by rememberSaveable { mutableStateOf(false) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val state by vm.state.collectAsState()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permission = granted
        if (granted) vm.refresh() else vm.stop()
    }
    DisposableEffect(owner, vm) {
        fun resume() { permission = allowed(); if (permission) vm.refresh() else vm.stop() }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) resume()
            if (event == Lifecycle.Event.ON_PAUSE) vm.stop()
        }
        owner.lifecycle.addObserver(observer)
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) resume()
        onDispose { owner.lifecycle.removeObserver(observer); vm.stop() }
    }
    WeatherIndicatorContent(state, permission) { showDetails = true }
    if (showDetails) AlertDialog(onDismissRequest = { showDetails = false }, title = { Text("Bulunduğun yerde hava") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!permission) {
                Text("Yaklaşık konumun yalnızca hava tahmini için Open-Meteo’ya gönderilir; hesabına kaydedilmez.")
                if (asked) TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())) }) { Text("Konum iznini ayarlardan aç") }
            }
            if (state.loading) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Konum ve hava durumu alınıyor…") }
            state.weather?.current?.let { current ->
                WeatherSymbol(weatherCondition(current.code).kind, Modifier.size(40.dp), current.isDay)
                Text("${weatherNumber(current.temperature)} °C · ${weatherCondition(current.code).title}", style = MaterialTheme.typography.titleLarge)
                Text("Rüzgâr ${weatherNumber(current.windSpeed)} km/sa · Yağış ${weatherNumber(current.precipitation)} mm")
                Text("Kaynak: Open-Meteo · Yaklaşık bulunduğun bölge", style = MaterialTheme.typography.bodySmall)
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }) { Text("Konum ayarları") } }
        } },
        confirmButton = { TextButton(enabled = !state.loading, onClick = {
            permission = allowed()
            if (permission) vm.refresh(force = true) else { asked = true; launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
        }) { Text(if (permission) "Yenile" else "Konumumu kullan") } },
        dismissButton = { TextButton(onClick = { showDetails = false }) { Text("Kapat") } })
}
