package com.pusula.app.admin

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pusula.app.Heading
import com.pusula.app.TurkeyCampMap
import com.pusula.app.data.Campsite
import com.pusula.app.data.DemoCatalog

internal fun LazyListScope.adminCampItems(camps: List<Campsite>, loading: Boolean, error: String?, query: String, category: String,
    onQuery: (String) -> Unit, onCategory: (String) -> Unit, onSelect: (String) -> Unit, onRetry: () -> Unit) {
    item { Heading("Kamp alanları", "Kamp alanlarını harita ve detaylarıyla incele.") }
    if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    if (error != null) item {
        Text(error, color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = onRetry) { Text("Yeniden dene") }
    }
    if (camps.isNotEmpty()) item(key = "admin-camp-map") { TurkeyCampMap(camps, onSelect) }
    item { OutlinedTextField(query, onQuery, label = { Text("Listede kamp alanı veya şehir ara") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
    item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Tümü", "Deniz", "Göl", "Orman", "Doğa", "Tesis").forEach { value -> FilterChip(selected = category == value, onClick = { onCategory(value) }, label = { Text(value) }) }
    } }
    val all = (DemoCatalog.campsites + camps).distinctBy { it.id }
    val filtered = all.filter { (category == "Tümü" || it.category.contains(category)) && (it.name.contains(query, true) || it.city.contains(query, true)) }
    item { Text("${filtered.size} kayıt listeleniyor · Haritada ${camps.size} alan", style = MaterialTheme.typography.labelMedium) }
    if (filtered.isEmpty() && !loading) item { Text("Aramana uygun kamp alanı bulunamadı.") }
    items(filtered, key = { it.id }) { camp ->
        Card(onClick = { onSelect(camp.id) }, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${camp.city} · ${camp.category}", color = MaterialTheme.colorScheme.primary)
                Text(camp.name, style = MaterialTheme.typography.titleLarge)
                Text(camp.facilities)
                Text("Detayları gör →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
