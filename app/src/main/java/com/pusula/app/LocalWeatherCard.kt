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
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.BorderStroke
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
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .45f))) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Bulunduğun yerde", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onTertiaryContainer)
                if (permission) IconButton(onClick = onRefresh, enabled = !state.loading, modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.ic_weather_refresh), contentDescription = "Hava durumunu yenile", tint = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
            if (!permission) {
                Text("Hava durumunu görmek için yaklaşık konumunu paylaşabilirsin.", style = MaterialTheme.typography.bodyMedium)
                Text("Konumun tahmin için Open-Meteo’ya gönderilir; hesabına kaydedilmez.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                FilledTonalButton(onClick = onRefresh, modifier = Modifier.heightIn(min = 48.dp)) { Text("Konumumu kullan") }
            }
            if (state.loading) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.tertiary)
                Text("Hava durumu güncelleniyor…", style = MaterialTheme.typography.bodyMedium)
            }
            state.weather?.let { weather ->
                val current = weather.current
                val condition = weatherCondition(current.code)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    WeatherSymbol(condition.kind, Modifier.size(52.dp), current.isDay)
                    Column(Modifier.weight(1f)) {
                        Text("${weatherNumber(current.temperature)}°", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        Text(condition.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LocalWeatherMetric("Rüzgâr", "${weatherNumber(current.windSpeed)} km/sa", Modifier.weight(1f))
                    LocalWeatherMetric("Yağış", "${weatherNumber(current.precipitation)} mm", Modifier.weight(1f))
                }
                val time = Instant.ofEpochSecond(current.time).atZone(ZoneId.of("Europe/Istanbul")).format(DateTimeFormatter.ofPattern("HH:mm"))
                Text("Open-Meteo · $time · Türkiye saati", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onRefresh) { Text("Yeniden dene") }
                    TextButton(onClick = onLocationSettings) { Text("Konum ayarları") }
                }
            }
        }
    }
}

@Composable private fun LocalWeatherMetric(label: String, value: String, modifier: Modifier) {
    Surface(modifier, color = MaterialTheme.colorScheme.surface.copy(alpha = .60f), shape = MaterialTheme.shapes.small) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall)
        }
    }
}
