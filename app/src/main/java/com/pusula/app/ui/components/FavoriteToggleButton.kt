package com.pusula.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pusula.app.R

@Composable internal fun FavoriteToggleButton(name: String, selected: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < .5f
    val red = if (dark) Color(0xFFFF7282) else Color(0xFFD52D47)
    val tint by animateColorAsState(if (selected) red else MaterialTheme.colorScheme.onSurfaceVariant, label = "favorite-color")
    val scale by animateFloatAsState(if (selected) 1.08f else 1f, spring(dampingRatio = .7f, stiffness = 600f), label = "favorite-scale")
    FilledIconToggleButton(checked = selected, onCheckedChange = { onToggle() }, modifier = modifier.size(48.dp),
        colors = IconButtonDefaults.filledIconToggleButtonColors(containerColor = MaterialTheme.colorScheme.surface,
            checkedContainerColor = if (dark) Color(0xFF42232B) else Color(0xFFFFEDEF))) {
        Icon(painterResource(if (selected) R.drawable.ic_favorite_filled else R.drawable.ic_nav_favorite),
            contentDescription = "$name · " + if (selected) "Favorilerden çıkar" else "Favorilere ekle",
            tint = tint, modifier = Modifier.size(23.dp).scale(scale))
    }
}
