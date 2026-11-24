package com.pusula.app.ui.camps

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.pusula.app.CampFeed
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable internal fun CampMapInfo(feed: CampFeed, onDismiss: () -> Unit) {
    val links = LocalUriHandler.current
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Harita bilgileri") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Her ilde adı ve tesis bilgileri bulunan en fazla beş kamp alanı gösterilir. Bu seçim kullanıcı puanı sıralaması değildir.")
            feed.snapshot?.let { snapshot ->
                val date = Instant.ofEpochMilli(snapshot.fetchedAt).atZone(ZoneId.of("Europe/Istanbul")).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                Text("Veri tarihi: $date · Türkiye saati")
                if (snapshot.stale || feed.error != null) Text("Son kayıtlı alanlar gösteriliyor. Yeni kayıtlar henüz alınamadı.")
            }
            Text("Kamp kayıtları ve harita: OpenStreetMap / Overpass. İl sınırları: geoBoundaries, OpenStreetMap 2021; CC BY-SA 2.0.")
            Text("Kamp kaydı, tesisin açık veya kampın izinli olduğunu garanti etmez. Gitmeden önce güncel durumu kontrol et. Harita zemini internet bağlantısı gerektirir.")
            TextButton(onClick = { links.openUri("https://www.openstreetmap.org/copyright") }) { Text("OpenStreetMap lisansı") }
            TextButton(onClick = { links.openUri("https://www.geoboundaries.org/") }) { Text("İl sınırı kaynağı") }
        }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text("Kapat") } })
}
