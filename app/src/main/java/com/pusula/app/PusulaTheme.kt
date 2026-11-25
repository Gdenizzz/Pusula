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

// Neutral surfaces carry the content; evergreen is reserved for selection and actions.
private val DayPalette = lightColorScheme(
    primary = Color(0xFF23644F), onPrimary = Color.White,
    primaryContainer = Color(0xFFE0EEE7), onPrimaryContainer = Color(0xFF194A39),
    secondary = Color(0xFF50636A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9EFF1), onSecondaryContainer = Color(0xFF344950),
    tertiary = Color(0xFF5D6E88), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE8EDF6), onTertiaryContainer = Color(0xFF35465D),
    background = Color(0xFFF4F6F7), onBackground = Color(0xFF222B30),
    surface = Color.White, onSurface = Color(0xFF222B30),
    surfaceVariant = Color(0xFFEBEFF1), onSurfaceVariant = Color(0xFF5D6A72),
    surfaceDim = Color(0xFFE2E7EA), surfaceBright = Color.White,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF0F3F5),
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFEAF0F2),
    surfaceContainerHighest = Color(0xFFE4EAED), surfaceTint = Color(0xFF23644F),
    outline = Color(0xFF7B8991), outlineVariant = Color(0xFFDCE3E7),
    inverseSurface = Color(0xFF293239), inverseOnSurface = Color(0xFFF0F4F5), inversePrimary = Color(0xFFA1D7BF),
    error = Color(0xFFB3261E), onError = Color.White,
    errorContainer = Color(0xFFFCE7E4), onErrorContainer = Color(0xFF7A1E19), scrim = Color(0xFF11191D)
)

private val NightPalette = darkColorScheme(
    primary = Color(0xFFA1D7BF), onPrimary = Color(0xFF133C2D),
    primaryContainer = Color(0xFF28473B), onPrimaryContainer = Color(0xFFD9EFE4),
    secondary = Color(0xFFB6C7CD), onSecondary = Color(0xFF23383F),
    secondaryContainer = Color(0xFF30434B), onSecondaryContainer = Color(0xFFDFEBEF),
    tertiary = Color(0xFFBDCBE5), onTertiary = Color(0xFF26384F),
    tertiaryContainer = Color(0xFF37465E), onTertiaryContainer = Color(0xFFE4EDFC),
    background = Color(0xFF11171B), onBackground = Color(0xFFE7EDF0),
    surface = Color(0xFF252E34), onSurface = Color(0xFFE7EDF0),
    surfaceVariant = Color(0xFF333F47), onSurfaceVariant = Color(0xFFB5C1C8),
    surfaceDim = Color(0xFF11171B), surfaceBright = Color(0xFF414C54),
    surfaceContainerLowest = Color(0xFF0B1115), surfaceContainerLow = Color(0xFF1B242A),
    surfaceContainer = Color(0xFF192228), surfaceContainerHigh = Color(0xFF2C373F),
    surfaceContainerHighest = Color(0xFF35414A), surfaceTint = Color(0xFFA1D7BF),
    outline = Color(0xFF87969F), outlineVariant = Color(0xFF3F4C55),
    inverseSurface = Color(0xFFE4EAED), inverseOnSurface = Color(0xFF293239), inversePrimary = Color(0xFF23644F),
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
