package com.pusula.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pusula.app.data.*
import kotlinx.coroutines.CancellationException

internal data class CampFeed(val snapshot: CampSnapshot? = null, val loading: Boolean = false, val error: String? = null) {
    val camps get() = snapshot?.camps.orEmpty()
    val allCamps get() = snapshot?.allCamps.orEmpty()
}

@Composable internal fun rememberCampFeed(enabled: Boolean, refresh: Int): State<CampFeed> {
    val context = LocalContext.current.applicationContext
    var lastRefresh by remember { mutableIntStateOf(refresh) }
    return produceState(CampFeed(), enabled, refresh) {
        if (!enabled) { value = CampFeed(); return@produceState }
        val saved = MapCampRepository.cached(context)
        value = CampFeed(saved, loading = true)
        val force = refresh != lastRefresh
        lastRefresh = refresh
        try { value = CampFeed(MapCampRepository.load(context, force = force)) }
        catch (error: CancellationException) { throw error }
        catch (error: Exception) { value = CampFeed(saved, error = error.message ?: "Kamp kayıtları alınamadı.") }
    }
}

@Composable internal fun CampFeedStatus(feed: CampFeed, onRefresh: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Kaynak: OpenStreetMap · Overpass API", style = MaterialTheme.typography.labelMedium)
        feed.snapshot?.let {
            val time = java.time.Instant.ofEpochMilli(it.fetchedAt).atZone(java.time.ZoneId.of("Europe/Istanbul")).format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
            Text("Son alınma: $time · ${it.camps.size} seçili alan", style = MaterialTheme.typography.bodySmall)
            if (it.stale) Text("Son başarılı kayıtlar gösteriliyor; güncel bilgiler kaynakta henüz alınamadı.", style = MaterialTheme.typography.bodySmall)
        }
        if (feed.loading) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Kamp kayıtları kontrol ediliyor…") }
        feed.error?.let { Text(it, color = MaterialTheme.colorScheme.error)
            if (feed.snapshot != null) Text("Son alınan kayıtlar gösteriliyor.")
        }
        OutlinedButton(onClick = onRefresh, enabled = !feed.loading) { Text("Kamp alanlarını yenile") }
        Text("İl başına bilgisi en dolu en fazla 5 isimli alan. Deniz, göl ve orman filtreleri yalnızca kaynakta bu bilgi varsa eşleşir.", style = MaterialTheme.typography.bodySmall)
    }
}
