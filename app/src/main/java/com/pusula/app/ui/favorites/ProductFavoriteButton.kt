package com.pusula.app.ui.favorites

import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pusula.app.R

@Composable internal fun ProductFavoriteButton(name: String, selected: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    FilledIconToggleButton(checked = selected, onCheckedChange = { onToggle() }, modifier = modifier.size(48.dp),
        colors = IconButtonDefaults.filledIconToggleButtonColors(containerColor = MaterialTheme.colorScheme.surface, checkedContainerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Icon(painterResource(if (selected) R.drawable.ic_favorite_filled else R.drawable.ic_nav_favorite),
            contentDescription = "$name · " + if (selected) "Favorilerden çıkar" else "Favorilere ekle", modifier = Modifier.size(24.dp))
    }
}
