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
    var information by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        val summary = when {
            feed.loading -> "Alanlar güncelleniyor…"
            feed.error != null && feed.snapshot == null -> "Kayıtlar alınamadı"
            feed.snapshot?.stale == true || feed.error != null -> "${feed.camps.size} alan · Kayıtlı veriler"
            else -> "${feed.camps.size} kamp alanı"
        }
        Text(summary, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        if (feed.loading) CircularProgressIndicator(Modifier.padding(14.dp).size(20.dp), strokeWidth = 2.dp)
        else IconButton(onClick = onRefresh, modifier = Modifier.size(48.dp)) {
            Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_action_refresh), contentDescription = "Kamp alanlarını yenile")
        }
        IconButton(onClick = { information = true }, modifier = Modifier.size(48.dp)) {
            Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_info_outline), contentDescription = "Harita bilgileri")
        }
    }
    if (information) com.pusula.app.ui.camps.CampMapInfo(feed) { information = false }
}
