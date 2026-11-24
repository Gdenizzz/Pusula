package com.pusula.app.ui.camps

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pusula.app.R

@Composable internal fun CampMapToolbar(onReset: () -> Unit, onExpand: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Kamp haritası", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        IconButton(onClick = onReset, modifier = Modifier.size(48.dp)) { Icon(painterResource(R.drawable.ic_map_reset), contentDescription = "Türkiye'ye dön") }
        IconButton(onClick = onExpand, modifier = Modifier.size(48.dp)) { Icon(painterResource(R.drawable.ic_map_expand), contentDescription = "Haritayı tam ekran aç") }
    }
}
