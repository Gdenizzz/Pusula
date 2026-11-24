package com.pusula.app.ui.favorites

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pusula.app.ui.components.FavoriteToggleButton

@Composable internal fun ProductFavoriteButton(name: String, selected: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) =
    FavoriteToggleButton(name, selected, onToggle, modifier)
