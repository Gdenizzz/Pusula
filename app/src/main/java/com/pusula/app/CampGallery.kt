package com.pusula.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pusula.app.data.Campsite

@Composable fun CampGallery(camp: Campsite) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Alanın görselleri", style = MaterialTheme.typography.titleLarge)
        if (camp.imageUrls.isEmpty()) Text("Bu alan için OpenStreetMap kaydında görsel bağlantısı bulunmuyor.")
        camp.imageUrls.forEach { url ->
            ProductPhoto(url, "⌖", camp.name, Modifier.fillMaxWidth().height(240.dp), detailed = true)
            Text("Görsel bağlantısı OpenStreetMap kaydından alınmıştır.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
