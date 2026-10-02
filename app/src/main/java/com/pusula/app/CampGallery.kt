package com.pusula.app
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import org.json.JSONObject

@Composable fun CampGallery(name: String) {
 val context=LocalContext.current
 val links=LocalUriHandler.current
 val photos=remember(name) {
  val all=JSONObject(context.assets.open("camp_photos.json").bufferedReader(Charsets.UTF_8).use { it.readText() })
  val list=all.optJSONArray(name)
  if (list==null) emptyList() else (0 until list.length()).map { list.getJSONObject(it) }
 }
 Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
  Text("Alanın görselleri",style=MaterialTheme.typography.titleLarge)
  if (photos.isEmpty()) Text("Bu alan için doğrulanmış fotoğraf henüz eklenmedi.")
  photos.forEach { photo ->
   ProductPhoto(photo.getString("url"),"⌖",name,Modifier.fillMaxWidth().height(240.dp),detailed=true)
   Text(photo.getString("credit"),style=MaterialTheme.typography.bodySmall)
   Text("Alanın kaynak fotoğrafı; ekrana sığdırılarak gösterilir.",style=MaterialTheme.typography.bodySmall)
   Row { TextButton(onClick={links.openUri(photo.getString("source"))}) { Text("Fotoğraf kaynağı") }; TextButton(onClick={links.openUri(photo.getString("license"))}) { Text("Lisans") } }
  }
 }
}
