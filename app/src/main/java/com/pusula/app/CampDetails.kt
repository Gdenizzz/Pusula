package com.pusula.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.pusula.app.data.Campsite
import com.pusula.app.data.campDirectionsUrl

/** Read-only details are shared with admin; only the customer receives favorite actions. */
internal fun LazyListScope.campDetailItems(camp: Campsite, isFavorite: Boolean = false, onFavorite: (() -> Unit)? = null) {
    item { CampGallery(camp) }
    item { Heading(camp.name, "${camp.city} · ${camp.description}") }
    item { Text(camp.facilities) }
    item {
        val links = LocalUriHandler.current
        Button(onClick = { links.openUri(campDirectionsUrl(camp)) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Google Haritalar'da yol tarifi") }
    }
    if (onFavorite != null) item {
        OutlinedButton(onClick = onFavorite, modifier = Modifier.fillMaxWidth()) { Text(if (isFavorite) "♥ Favorilerden çıkar" else "♡ Favorilere ekle") }
    }
    item(key = "camp-weather:${camp.id}") { CampWeatherCard(camp) }
    item {
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Kaynak bilgileri", style = MaterialTheme.typography.titleMedium)
            Text("OpenStreetMap · Overpass API")
            Text(camp.recommendation)
            if (camp.address.isNotBlank()) Text("Adres: ${camp.address}")
            if (camp.phone.isNotBlank()) Text("Telefon: ${camp.phone}")
            val links = LocalUriHandler.current
            camp.website?.let { website -> TextButton(onClick = { links.openUri(website) }) { Text("Tesisin web sitesi") } }
            TextButton(onClick = { links.openUri(camp.sourceUrl) }) { Text("OpenStreetMap kaydını gör") }
            Text("Gitmeden önce çalışma durumunu ve kamp izinlerini doğrula.", style = MaterialTheme.typography.bodySmall)
        } }
    }
}
