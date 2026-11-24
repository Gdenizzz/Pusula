package com.pusula.app

import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import android.content.Context
import android.content.ContextWrapper
import android.app.Activity
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// All surface roles are explicit so default Material purple/green tints never leak into cards.
private val DayPalette = lightColorScheme(
    primary = Color(0xFF174C3C), onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F0E9), onPrimaryContainer = Color(0xFF103B2D),
    secondary = Color(0xFFA24725), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE6D8), onSecondaryContainer = Color(0xFF753418),
    tertiary = Color(0xFF365C78), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE4EEF6), onTertiaryContainer = Color(0xFF203E54),
    background = Color(0xFFF5F6F8), onBackground = Color(0xFF1D2C34),
    surface = Color.White, onSurface = Color(0xFF1D2C34),
    surfaceVariant = Color(0xFFEEF1F3), onSurfaceVariant = Color(0xFF55636D),
    surfaceDim = Color(0xFFE2E7EB), surfaceBright = Color.White,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF7F9FA),
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFEDF1F4),
    surfaceContainerHighest = Color(0xFFE4EAF0), surfaceTint = Color(0xFF174C3C),
    outline = Color(0xFF76858F), outlineVariant = Color(0xFFDCE3E8),
    inverseSurface = Color(0xFF27363E), inverseOnSurface = Color(0xFFF2F6F8), inversePrimary = Color(0xFFA6DFC3),
    error = Color(0xFFB3261E), onError = Color.White,
    errorContainer = Color(0xFFFCE7E4), onErrorContainer = Color(0xFF7A1E19), scrim = Color(0xFF101A22)
)

private val NightPalette = darkColorScheme(
    primary = Color(0xFFA6DFC3), onPrimary = Color(0xFF0D3827),
    primaryContainer = Color(0xFF254638), onPrimaryContainer = Color(0xFFC7EFDB),
    secondary = Color(0xFFFFB68F), onSecondary = Color(0xFF54240C),
    secondaryContainer = Color(0xFF503323), onSecondaryContainer = Color(0xFFFFDBC6),
    tertiary = Color(0xFFACCEE9), onTertiary = Color(0xFF17354C),
    tertiaryContainer = Color(0xFF2B465D), onTertiaryContainer = Color(0xFFD3E9FA),
    background = Color(0xFF10181F), onBackground = Color(0xFFEDF3F7),
    surface = Color(0xFF19242D), onSurface = Color(0xFFEDF3F7),
    surfaceVariant = Color(0xFF283740), onSurfaceVariant = Color(0xFFB6C5CF),
    surfaceDim = Color(0xFF10181F), surfaceBright = Color(0xFF34434D),
    surfaceContainerLowest = Color(0xFF0C141A), surfaceContainerLow = Color(0xFF16212A),
    surfaceContainer = Color(0xFF19242D), surfaceContainerHigh = Color(0xFF22303A),
    surfaceContainerHighest = Color(0xFF2B3B46), surfaceTint = Color(0xFFA6DFC3),
    outline = Color(0xFF8497A4), outlineVariant = Color(0xFF344650),
    inverseSurface = Color(0xFFE2EAF0), inverseOnSurface = Color(0xFF22313B), inversePrimary = Color(0xFF174C3C),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF70302D), onErrorContainer = Color(0xFFFFDAD6), scrim = Color.Black
)

@Composable
internal fun PusulaTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) SideEffect {
        val window = view.context.themeActivity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(colorScheme = if (dark) NightPalette else DayPalette,
        typography = Typography(
            headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.6).sp),
            headlineMedium = TextStyle(fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp),
            headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.SemiBold),
            titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 29.sp, fontWeight = FontWeight.SemiBold),
            titleMedium = TextStyle(fontSize = 19.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
            titleSmall = TextStyle(fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold),
            bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 26.sp),
            bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
            bodySmall = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
            labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
            labelMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
            labelSmall = TextStyle(fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium)
        ), shapes = Shapes(extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp), extraLarge = RoundedCornerShape(28.dp))) {
        Box(Modifier.fillMaxSize()) { NatureBackdrop(); content() }
    }
}

private fun Context.themeActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        val base = current.baseContext
        if (base === current) return null
        current = base
    }
    return current as? Activity
}

@Composable internal fun keyboardIsVisible(): Boolean =
    androidx.compose.foundation.layout.WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
