package com.pusula.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Decorative only: never intercepts gestures or sits in front of screen content. */
@Composable
internal fun NatureBackdrop() {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(colors.background, colors.secondaryContainer.copy(alpha = .35f))))
        val unit = size.width / 8f
        repeat(7) { i ->
            val path = Path().apply {
                moveTo(-unit, size.height * .56f + i * unit * .38f)
                cubicTo(size.width * .35f, size.height * .26f + i * unit * .45f,
                    size.width * .5f, size.height * 1.03f + i * unit * .18f,
                    size.width + unit, size.height * .64f + i * unit * .3f)
            }
            drawPath(path, colors.primary.copy(alpha = .055f), style = Stroke(1.dp.toPx()))
        }
    }
}

@Composable
internal fun OutdoorHero(title: String, subtitle: String) {
    val inspecting = LocalInspectionMode.current
    // A short entrance only: do not redraw continuously while scrolling.
    var entered by remember { mutableStateOf(inspecting) }
    LaunchedEffect(Unit) { entered = true }
    val drift = animateFloatAsState(if (entered) .45f else 0f, tween(650), label = "Bulut girişi")
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF173F36), Color(0xFF34715A))))) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width; val h = size.height
            val sun = Offset(w * .86f, h * .24f)
            drawCircle(Color(0xFFF3D492).copy(alpha = .09f), 49.dp.toPx(), sun)
            drawCircle(Color(0xFFF3D492).copy(alpha = .15f), 32.dp.toPx(), sun)
            drawCircle(Color(0xFFF3D492), 18.dp.toPx(), sun)
            val cloudX = w * .70f + drift.value * 14.dp.toPx()
            drawLine(Color.White.copy(alpha = .16f), Offset(cloudX, h * .34f), Offset(cloudX + 48.dp.toPx(), h * .34f), 6.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            fun mountain(points: List<Offset>, color: Color) {
                val path = Path().apply {
                    moveTo(0f, h)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(w, h); close()
                }
                drawPath(path, color)
            }
            mountain(listOf(Offset(0f,h*.85f),Offset(w*.25f,h*.61f),Offset(w*.46f,h*.85f),Offset(w*.72f,h*.57f),Offset(w,h*.84f)),Color(0xFF53836D))
            mountain(listOf(Offset(0f,h*.94f),Offset(w*.21f,h*.77f),Offset(w*.50f,h*.93f),Offset(w*.81f,h*.74f),Offset(w,h*.88f)),Color(0xFF2C604E))
            drawOval(Color(0xFF173F36), topLeft = Offset(-w*.2f,h*.89f), size = androidx.compose.ui.geometry.Size(w*1.5f,h*.4f))
            fun tree(x: Float, y: Float, height: Float) {
                val path = Path().apply { moveTo(x,y-height); lineTo(x-height*.36f,y); lineTo(x+height*.36f,y); close() }
                drawPath(path,Color(0xFF102F29))
                drawLine(Color(0xFF102F29),Offset(x,y),Offset(x,y+height*.16f),3.dp.toPx())
            }
            tree(w*.10f,h*.96f,39.dp.toPx()); tree(w*.19f,h*.96f,26.dp.toPx()); tree(w*.88f,h*.94f,46.dp.toPx())
            val tent = Path().apply { moveTo(w*.51f,h*.94f); lineTo(w*.63f,h*.78f); lineTo(w*.78f,h*.94f); close() }
            drawPath(tent,Color(0xFFE9BA77))
            val door = Path().apply { moveTo(w*.57f,h*.94f); lineTo(w*.63f,h*.82f); lineTo(w*.67f,h*.94f); close() }
            drawPath(door,Color(0xFF6C573D))
        }
        Column(Modifier.padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = Color.White.copy(alpha = .13f), shape = RoundedCornerShape(50)) {
                Text("PUSULA  /  DOĞAYA DOĞRU", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Color(0xFFE4F0DF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE1EDE3), modifier = Modifier.fillMaxWidth(.88f))
        }
    }
}

@Composable
internal fun PusulaBrand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        val primary = MaterialTheme.colorScheme.primary
        Canvas(Modifier.size(30.dp)) {
            val c = center; val r = size.minDimension * .44f
            drawCircle(primary.copy(alpha = .14f), r)
            drawCircle(primary, r, style = Stroke(1.4.dp.toPx()))
            val needle = Path().apply { moveTo(c.x+r*.4f,c.y-r*.66f); lineTo(c.x+r*.14f,c.y+r*.18f); lineTo(c.x-r*.40f,c.y+r*.66f); lineTo(c.x-r*.14f,c.y-r*.18f); close() }
            drawPath(needle,primary)
        }
        Text("Pusula", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = primary)
    }
}

@Composable
internal fun PusulaNavigationBar(selected: Int, onSelect: (Int) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
        listOf("Mağaza", "Keşfet", "Favoriler", "Sepet", "Profil").forEachIndexed { index, title ->
            NavigationBarItem(selected = selected == index, onClick = { onSelect(index) },
                icon = { DestinationIcon(index, selected == index) }, label = { Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1, fontWeight = if (selected == index) FontWeight.Bold else FontWeight.Medium) })
        }
    }
}

@Composable
private fun DestinationIcon(index: Int, selected: Boolean) {
    val ink = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(25.dp)) {
        val w=size.width; val h=size.height; val stroke=Stroke(1.8.dp.toPx(), cap=androidx.compose.ui.graphics.StrokeCap.Round, join=androidx.compose.ui.graphics.StrokeJoin.Round)
        val path=Path()
        when(index) {
            0 -> {
                path.moveTo(w*.1f,h*.85f); path.lineTo(w*.5f,h*.15f); path.lineTo(w*.9f,h*.85f); path.close()
                drawPath(path,ink,style=stroke)
                drawLine(ink,Offset(w*.5f,h*.4f),Offset(w*.5f,h*.85f),stroke.width)
            }
            1 -> {
                drawCircle(ink,w*.40f,style=stroke)
                path.moveTo(w*.66f,h*.27f); path.lineTo(w*.58f,h*.58f); path.lineTo(w*.30f,h*.73f); path.lineTo(w*.41f,h*.41f); path.close()
                drawPath(path,ink,style=stroke)
            }
            2 -> {
                path.moveTo(w*.50f,h*.88f)
                path.cubicTo(w*-.15f,h*.43f,w*.07f,h*.02f,w*.50f,h*.30f)
                path.cubicTo(w*.93f,h*.02f,w*1.15f,h*.43f,w*.50f,h*.88f)
                drawPath(path,ink,style=stroke)
            }
            3 -> {
                path.moveTo(w*.19f,h*.32f); path.lineTo(w*.23f,h*.86f); path.lineTo(w*.78f,h*.86f); path.lineTo(w*.82f,h*.32f); path.close()
                drawPath(path,ink,style=stroke)
                drawArc(ink,180f,180f,false,topLeft=Offset(w*.35f,h*.10f),size=androidx.compose.ui.geometry.Size(w*.3f,h*.43f),style=stroke)
            }
            else -> {
                drawCircle(ink,w*.16f,center=Offset(w*.5f,h*.29f),style=stroke)
                path.moveTo(w*.16f,h*.88f); path.cubicTo(w*.16f,h*.51f,w*.84f,h*.51f,w*.84f,h*.88f)
                drawPath(path,ink,style=stroke)
            }
        }
    }
}
