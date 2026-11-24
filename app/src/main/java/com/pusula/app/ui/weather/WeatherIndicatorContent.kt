package com.pusula.app.ui.weather

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pusula.app.WeatherSymbol
import com.pusula.app.data.WeatherKind
import com.pusula.app.data.weatherCondition
import com.pusula.app.presentation.LocalWeatherState
import com.pusula.app.weatherNumber

@Composable internal fun WeatherIndicatorContent(state: LocalWeatherState, permission: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.widthIn(min = 72.dp, max = 126.dp).heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val current = state.weather?.current
            if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else WeatherSymbol(current?.let { weatherCondition(it.code).kind } ?: WeatherKind.CLOUD, Modifier.size(24.dp), current?.isDay ?: true)
            Column {
                Text(current?.let { "${weatherNumber(it.temperature)}°" } ?: if (state.loading) "…" else "Hava", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                val label = when {
                    state.loading -> "Yükleniyor"
                    !permission -> "Konum seç"
                    state.error != null -> "Yeniden dene"
                    current != null -> when (weatherCondition(current.code).kind) {
                        WeatherKind.CLEAR -> if (current.isDay) "Güneşli" else "Açık"
                        WeatherKind.CLOUD -> "Bulutlu"
                        WeatherKind.FOG -> "Sisli"
                        WeatherKind.RAIN -> "Yağmurlu"
                        WeatherKind.SNOW -> "Karlı"
                        WeatherKind.STORM -> "Fırtına"
                        WeatherKind.UNKNOWN -> "Tahmin"
                    }
                    else -> "Konumum"
                }
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
