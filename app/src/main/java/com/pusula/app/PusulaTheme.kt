package com.pusula.app

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize

@Composable
internal fun PusulaTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    val palette = if (dark) darkColorScheme(
        primary = Color(0xFF9ED5B5), onPrimary = Color(0xFF103828),
        background = Color(0xFF101C18), surface = Color(0xFF192923),
        onBackground = Color(0xFFE3EAE3), onSurface = Color(0xFFE3EAE3),
        surfaceVariant = Color(0xFF2B3E34), onSurfaceVariant = Color(0xFFBDCBBF),
        secondary = Color(0xFFD9BF91), secondaryContainer = Color(0xFF304C3E), onSecondaryContainer = Color(0xFFD9ECDC),
        primaryContainer = Color(0xFF254D3C), onPrimaryContainer = Color(0xFFD0EEDB),
        surfaceContainer = Color(0xFF192923), surfaceContainerHighest = Color(0xFF24382E),
        outline = Color(0xFF84968A), outlineVariant = Color(0xFF3A5143)
    ) else lightColorScheme(
        primary = Color(0xFF23563F), onPrimary = Color.White,
        background = Color(0xFFF6F4EC), surface = Color(0xFFFFFCF5),
        onBackground = Color(0xFF1C3027), onSurface = Color(0xFF1C3027),
        surfaceVariant = Color(0xFFE8ECDD), onSurfaceVariant = Color(0xFF4B5D50),
        secondary = Color(0xFF786142), secondaryContainer = Color(0xFFE4EBD9), onSecondaryContainer = Color(0xFF254B36),
        primaryContainer = Color(0xFFD6E8D5), onPrimaryContainer = Color(0xFF163B29),
        surfaceContainer = Color(0xFFF3F2E8), surfaceContainerHighest = Color(0xFFEAEEDF),
        outline = Color(0xFF72836E), outlineVariant = Color(0xFFD4DDCA)
    )
    MaterialTheme(colorScheme = palette, typography = Typography(
        bodyLarge = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, lineHeight = 27.sp),
        bodyMedium = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
        bodySmall = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
        labelLarge = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        labelMedium = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        labelSmall = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
        titleSmall = androidx.compose.ui.text.TextStyle(fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold)
    ), shapes = Shapes(
        small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        large = androidx.compose.foundation.shape.RoundedCornerShape(26.dp)
    )) {
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.fillMaxSize()) {
            NatureBackdrop()
            content()
        }
    }
}
