package com.pusula.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pusula.app.data.*
import kotlinx.coroutines.CancellationException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data class CampWeatherState(val weather: CampWeather? = null, val loading: Boolean = false, val error: Boolean = false)
private val weatherLocale = Locale.forLanguageTag("tr-TR")
private val weatherZone = ZoneId.of("Europe/Istanbul")

@Composable internal fun CampWeatherCard(camp: Campsite) {
    if (androidx.compose.ui.platform.LocalInspectionMode.current) {
        CampWeatherContent(CampWeatherState(PreviewFixtures.weather)) {}; return
    }
    val location = weatherLocation(camp)
    if (location == null) {
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) {
            Text("Hava durumu", style = MaterialTheme.typography.titleLarge)
            Text("Bu kamp alanının geçerli koordinatı bulunmadığından hava tahmini gösterilemiyor.")
        } }
        return
    }
    // Dispose the previous location's state before a different campsite can draw a weather card.
    key(location) {
        var attempt by remember { mutableIntStateOf(0) }
        val state by produceState(CampWeatherState(loading = true), location, attempt) {
            val saved = CampWeatherRepository.cached(location)
            value = CampWeatherState(saved, loading = true)
            try { value = CampWeatherState(CampWeatherRepository.load(location, force = attempt > 0)) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { value = CampWeatherState(saved, error = true) }
        }
        CampWeatherContent(state) { attempt++ }
    }
}

@Composable internal fun CampWeatherContent(state: CampWeatherState, onRefresh: () -> Unit) {
    val links = LocalUriHandler.current
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Hava durumu", style = MaterialTheme.typography.titleLarge)
            Text("Kamp alanının bulunduğu konum için", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (state.loading) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Hava tahmini alınıyor…") }
            if (state.error) {
                Text(if (state.weather == null) "Hava durumu alınamadı. İnternet bağlantını kontrol edip yeniden dene."
                    else "Tahmin yenilenemedi. Bu konum için son alınan bilgiler gösteriliyor.", color = MaterialTheme.colorScheme.error)
            }
            state.weather?.let { weather ->
                val current = weather.current
                val condition = weatherCondition(current.code)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    WeatherSymbol(condition.kind, Modifier.size(48.dp), current.isDay)
                    Column(Modifier.weight(1f)) {
                        Text("${weatherNumber(current.temperature)} °C", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Text(condition.title, style = MaterialTheme.typography.titleMedium)
                        Text("Hissedilen ${weatherNumber(current.apparentTemperature)} °C", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    WeatherMetric("Rüzgâr", "${weatherNumber(current.windSpeed)} km/sa", Modifier.weight(1f))
                    WeatherMetric("Yağış", "${weatherNumber(current.precipitation)} mm", Modifier.weight(1f))
                }
                val time = Instant.ofEpochSecond(current.time).atZone(weatherZone).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", weatherLocale))
                Text("Tahmin saati: $time · Türkiye saati", style = MaterialTheme.typography.bodySmall)
                HorizontalDivider()
                Text("${weather.days.size} günlük tahmin", style = MaterialTheme.typography.titleMedium)
                val today = LocalDate.now(weatherZone)
                weather.days.forEach { day ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            WeatherSymbol(weatherCondition(day.code).kind, Modifier.size(26.dp))
                            Text(when (day.date) {
                                today -> "Bugün"
                                today.plusDays(1) -> "Yarın"
                                else -> day.date.format(DateTimeFormatter.ofPattern("d MMM EEE", weatherLocale))
                            }, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text("${weatherNumber(day.minimum)}° / ${weatherNumber(day.maximum)}°", style = MaterialTheme.typography.titleSmall)
                        }
                        Text(weatherCondition(day.code).title, style = MaterialTheme.typography.bodyMedium)
                        Text("Yağış olasılığı: ${day.rainProbability?.let { "%$it" } ?: "—"} · En yüksek rüzgâr: ${weatherNumber(day.windSpeed)} km/sa", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("Sıcaklıklar en düşük / en yüksek olarak gösterilir. Koordinata dayalı model tahminidir; arazideki koşullar farklı olabilir.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = onRefresh, enabled = !state.loading, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(if (state.error) "Yeniden dene" else "Hava durumunu yenile")
            }
            TextButton(onClick = { links.openUri("https://open-meteo.com/") }) { Text("Hava tahmini: Open-Meteo") }
        }
    }
}

internal fun weatherNumber(number: Double?): String = number?.let { String.format(weatherLocale, "%.1f", it) } ?: "—"
@Composable private fun WeatherMetric(title: String, value: String, modifier: Modifier) {
    Column(modifier) { Text(title, style = MaterialTheme.typography.labelMedium); Text(value, style = MaterialTheme.typography.titleMedium) }
}

@Composable internal fun WeatherSymbol(kind: WeatherKind, modifier: Modifier, isDay: Boolean = true) {
    val color = MaterialTheme.colorScheme.primary
    val sun = MaterialTheme.colorScheme.secondary
    val background = MaterialTheme.colorScheme.surfaceContainer
    Canvas(modifier) {
        val w = size.width; val h = size.height
        if (kind == WeatherKind.CLEAR) {
            drawCircle(sun, w * .28f, Offset(w * .5f, h * .45f))
            if (!isDay) drawCircle(background, w * .26f, Offset(w * .64f, h * .32f))
            return@Canvas
        }
        if (kind == WeatherKind.UNKNOWN) { drawCircle(color.copy(alpha = .35f), w * .22f, center); return@Canvas }
        drawCircle(color, w * .21f, Offset(w * .37f, h * .37f))
        drawCircle(color, w * .17f, Offset(w * .65f, h * .44f))
        drawRoundRect(color, Offset(w * .15f, h * .39f), Size(w * .7f, h * .26f), CornerRadius(w * .12f))
        if (kind == WeatherKind.FOG) {
            drawLine(color, Offset(w * .15f, h * .77f), Offset(w * .85f, h * .77f), w * .045f)
            drawLine(color, Offset(w * .25f, h * .9f), Offset(w * .75f, h * .9f), w * .045f)
        }
        if (kind == WeatherKind.RAIN || kind == WeatherKind.SNOW) {
            for (i in 0..2) {
                val x = w * (.3f + i * .2f)
                drawLine(color, Offset(x, h * .76f), Offset(x - w * .06f, h * .9f), w * .045f)
                if (kind == WeatherKind.SNOW) drawLine(color, Offset(x - w * .07f, h * .79f), Offset(x + w * .02f, h * .86f), w * .035f)
            }
        }
        if (kind == WeatherKind.STORM) {
            val bolt = Path().apply { moveTo(w * .53f, h * .65f); lineTo(w * .38f, h * .84f); lineTo(w * .52f, h * .84f); lineTo(w * .43f, h); lineTo(w * .68f, h * .75f); lineTo(w * .54f, h * .75f); close() }
            drawPath(bolt, sun)
        }
    }
}
