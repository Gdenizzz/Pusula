package com.pusula.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pusula.app.R

/** Bundled artwork keeps the hero available offline; copy stays accessible native text. */
@Composable internal fun OutdoorPhotoHero(title: String, subtitle: String, compact: Boolean) {
    Box(Modifier.fillMaxWidth().heightIn(min = if (compact) 240.dp else 272.dp).clip(RoundedCornerShape(24.dp))) {
        Image(painterResource(R.drawable.camp_forest_hero), contentDescription = null,
            contentScale = ContentScale.Crop, alignment = Alignment.Center,
            modifier = Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(
            Color(0xFF111B15).copy(alpha = .06f),
            Color(0xFF111B15).copy(alpha = .45f),
            Color(0xFF101914).copy(alpha = .94f)
        ))))
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("DOĞAYA HAZIR", color = Color(0xFFFFC38F), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.6.sp)
            Text(title, color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Text(subtitle, color = Color(0xFFF4EEE4), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
