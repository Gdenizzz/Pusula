package com.pusula.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun NatureBackdrop() {
    // Quiet canvas separates content cards from app chrome.
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
}

@Composable internal fun OutdoorHero(title: String, subtitle: String, compact: Boolean = false) {
    com.pusula.app.ui.components.OutdoorPhotoHero(title, subtitle, compact)
}

@Composable internal fun PusulaBrand() {
    val colors=MaterialTheme.colorScheme
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
        Canvas(Modifier.size(31.dp)) {
            val r=size.minDimension*.44f; val c=center
            drawCircle(colors.primaryContainer,r)
            drawCircle(colors.primary,r,style=Stroke(1.4.dp.toPx()))
            val north=Path().apply { moveTo(c.x+r*.42f,c.y-r*.7f);lineTo(c.x+r*.15f,c.y+r*.15f);lineTo(c.x-r*.15f,c.y-r*.15f);close() }
            val south=Path().apply { moveTo(c.x-r*.42f,c.y+r*.7f);lineTo(c.x-r*.15f,c.y-r*.15f);lineTo(c.x+r*.15f,c.y+r*.15f);close() }
            drawPath(north,colors.secondary);drawPath(south,colors.primary)
        }
        Text("Pusula",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,color=colors.onSurface,letterSpacing=(-.5).sp)
    }
}

@Composable internal fun pusulaNavigationColors() = NavigationBarItemDefaults.colors(
    selectedIconColor=MaterialTheme.colorScheme.onPrimaryContainer,
    selectedTextColor=MaterialTheme.colorScheme.onSurface,
    indicatorColor=MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor=MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor=MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable internal fun PusulaNavigationBar(selected: Int,onSelect:(Int)->Unit) {
    Column {
        HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant,thickness=1.dp)
        NavigationBar(containerColor=MaterialTheme.colorScheme.surfaceContainer,tonalElevation=0.dp) {
            listOf("Mağaza","Keşfet","Favoriler","Sepet","Profil").forEachIndexed { index,title ->
                val icon=when(index) {0->R.drawable.ic_nav_store;1->R.drawable.ic_nav_explore;2->R.drawable.ic_nav_favorite;3->R.drawable.ic_nav_bag;else->R.drawable.ic_nav_profile}
                NavigationBarItem(selected=selected==index,onClick={onSelect(index)},colors=pusulaNavigationColors(),
                    icon={Icon(painterResource(icon),contentDescription=null,modifier=Modifier.size(26.dp))},
                    label={Text(title,style=MaterialTheme.typography.labelSmall,maxLines=1,fontWeight=if(selected==index) FontWeight.Bold else FontWeight.Medium)})
            }
        }
    }
}
