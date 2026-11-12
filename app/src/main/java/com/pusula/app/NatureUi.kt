package com.pusula.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun NatureBackdrop() {
    // Neutral background keeps colored buttons, photos and text easy to distinguish.
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
}

@Composable internal fun OutdoorHero(title: String, subtitle: String, compact: Boolean = false) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF142E2C), Color(0xFF25463E))))) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width; val h = size.height
            val sun = Offset(w * .88f, h * .25f)
            drawCircle(Color(0xFFF1A46E).copy(alpha = .08f), 42.dp.toPx(), sun)
            drawCircle(Color(0xFFF1A46E), 19.dp.toPx(), sun)
            fun mountain(points: List<Offset>, color: Color) {
                val path = Path().apply { moveTo(0f,h); points.forEach { lineTo(it.x,it.y) }; lineTo(w,h); close() }
                drawPath(path,color)
            }
            mountain(listOf(Offset(0f,h*.98f),Offset(w*.25f,h*.76f),Offset(w*.45f,h*.96f),Offset(w*.78f,h*.63f),Offset(w,h*.89f)),Color(0xFF47695B))
            mountain(listOf(Offset(0f,h),Offset(w*.29f,h*.92f),Offset(w*.60f,h*.99f),Offset(w*.89f,h*.80f),Offset(w,h*.88f)),Color(0xFF315346))
            val tent = Path().apply { moveTo(w*.65f,h*.98f); lineTo(w*.77f,h*.74f); lineTo(w*.93f,h*.98f); close() }
            drawPath(tent,Color(0xFFEFB080))
            val door = Path().apply { moveTo(w*.72f,h*.98f); lineTo(w*.77f,h*.79f); lineTo(w*.82f,h*.98f); close() }
            drawPath(door,Color(0xFF8C4C2D))
            val tree = Path().apply { moveTo(w*.16f,h*.80f); lineTo(w*.10f,h*.99f); lineTo(w*.22f,h*.99f); close() }
            drawPath(tree,Color(0xFF102F29))
        }
        Column(Modifier.padding(start=24.dp,end=24.dp,top=24.dp,bottom=if(compact) 66.dp else 90.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(Color(0xFFF1A46E)))
                Text("KAMP · KEŞİF · EKİPMAN",color=Color(0xFFE8D7C6),fontSize=11.sp,fontWeight=FontWeight.SemiBold,letterSpacing=1.sp)
            }
            Text(title,style=MaterialTheme.typography.headlineMedium,color=Color.White,modifier=Modifier.fillMaxWidth(.85f))
            Text(subtitle,style=MaterialTheme.typography.bodyMedium,color=Color(0xFFE2ECE7),modifier=Modifier.fillMaxWidth(.79f))
        }
    }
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
    selectedIconColor=MaterialTheme.colorScheme.onSecondaryContainer,
    selectedTextColor=MaterialTheme.colorScheme.onSurface,
    indicatorColor=MaterialTheme.colorScheme.secondaryContainer,
    unselectedIconColor=MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor=MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable internal fun PusulaNavigationBar(selected: Int,onSelect:(Int)->Unit) {
    Column {
        HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant,thickness=1.dp)
        NavigationBar(containerColor=MaterialTheme.colorScheme.surface,tonalElevation=0.dp) {
            listOf("Mağaza","Keşfet","Favoriler","Sepet","Profil").forEachIndexed { index,title ->
                val icon=when(index) {0->R.drawable.ic_nav_store;1->R.drawable.ic_nav_explore;2->R.drawable.ic_nav_favorite;3->R.drawable.ic_nav_bag;else->R.drawable.ic_nav_profile}
                NavigationBarItem(selected=selected==index,onClick={onSelect(index)},colors=pusulaNavigationColors(),
                    icon={Icon(painterResource(icon),contentDescription=null,modifier=Modifier.size(26.dp))},
                    label={Text(title,style=MaterialTheme.typography.labelSmall,maxLines=1,fontWeight=if(selected==index) FontWeight.Bold else FontWeight.Medium)})
            }
        }
    }
}
