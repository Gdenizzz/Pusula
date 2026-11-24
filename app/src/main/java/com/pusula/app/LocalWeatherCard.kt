package com.pusula.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.net.toUri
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
import androidx.lifecycle.*
import com.pusula.app.data.*
import com.pusula.app.presentation.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable internal fun LocalWeatherCard() {
    if (LocalInspectionMode.current) { LocalWeatherContent(LocalWeatherState(weather = PreviewFixtures.weather), true, {}, {}); return }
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
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LocalWeatherContent(state, permission, onRefresh = {
            permission = allowed()
            if (permission) vm.refresh(force = true) else { asked = true; launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
        }, onLocationSettings = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) })
        if (asked && !permission) TextButton(onClick = {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
        }) { Text("Konum iznini ayarlardan aç") }
    }
}

@Composable internal fun LocalWeatherContent(state: LocalWeatherState, permission: Boolean, onRefresh: () -> Unit, onLocationSettings: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Bulunduğun yerde hava durumu", style = MaterialTheme.typography.titleMedium)
            if (!permission) Text("Yaklaşık konumunu kullanarak hava durumunu gösterebiliriz. İzin verdiğinde konumun tahmin almak için Open-Meteo’ya gönderilir; hesabına kaydedilmez.", style = MaterialTheme.typography.bodyMedium)
            if (state.loading) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Konumun ve hava durumu alınıyor…") }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            state.weather?.let { weather ->
                Text("${String.format(Locale.forLanguageTag("tr-TR"), "%.1f", weather.current.temperature)} °C · ${weatherCondition(weather.current.code).title}", style = MaterialTheme.typography.headlineSmall)
                Text("Rüzgâr: ${weather.current.windSpeed?.let { "$it km/sa" } ?: "—"} · Yağış: ${weather.current.precipitation?.let { "$it mm" } ?: "—"}")
                val time = Instant.ofEpochSecond(weather.current.time).atZone(ZoneId.of("Europe/Istanbul")).format(DateTimeFormatter.ofPattern("dd.MM HH:mm"))
                Text("Yaklaşık bulunduğun bölge · $time · Türkiye saati", style = MaterialTheme.typography.bodySmall)
            }
            OutlinedButton(onClick = onRefresh, enabled = !state.loading, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(if (!permission) "Konumumu kullan" else "Konumu ve hava durumunu yenile")
            }
            if (state.error != null) TextButton(onClick = onLocationSettings) { Text("Konum ayarlarını aç") }
            if (permission) Text("Hava tahmini: Open-Meteo · Kamp alanlarının tahmini kendi detay sayfalarındadır.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
