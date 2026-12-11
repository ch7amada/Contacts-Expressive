package org.fossify.contacts.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import org.fossify.commons.extensions.areSystemAnimationsEnabled
import org.fossify.commons.extensions.isAutoTheme
import org.fossify.commons.extensions.isBlackAndWhiteTheme
import org.fossify.commons.extensions.isDynamicTheme
import org.fossify.commons.helpers.FONT_SIZE_EXTRA_LARGE
import org.fossify.commons.helpers.FONT_SIZE_LARGE
import org.fossify.commons.helpers.FONT_SIZE_SMALL
import org.fossify.contacts.extensions.config

// Brand-preserving emerald/sage Material 3 tonal palette (Fossify Contacts green identity)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1F6A4A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA8F2C9),
    onPrimaryContainer = Color(0xFF002113),
    secondary = Color(0xFF4D6356),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCFE9D8),
    onSecondaryContainer = Color(0xFF0A1F15),
    tertiary = Color(0xFF3C6472),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC0E9FA),
    onTertiaryContainer = Color(0xFF001F29),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5FBF5),
    onBackground = Color(0xFF171D19),
    surface = Color(0xFFF5FBF5),
    onSurface = Color(0xFF171D19),
    surfaceVariant = Color(0xFFDCE5DD),
    onSurfaceVariant = Color(0xFF404943),
    outline = Color(0xFF707972),
    outlineVariant = Color(0xFFC0C9C1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF5EF),
    surfaceContainer = Color(0xFFE9EFE9),
    surfaceContainerHigh = Color(0xFFE3EAE4),
    surfaceContainerHighest = Color(0xFFDDE4DE),
    inverseSurface = Color(0xFF2C322E),
    inverseOnSurface = Color(0xFFECF2EC),
    inversePrimary = Color(0xFF8CD5AE),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8CD5AE),
    onPrimary = Color(0xFF003823),
    primaryContainer = Color(0xFF005235),
    onPrimaryContainer = Color(0xFFA8F2C9),
    secondary = Color(0xFFB4CCBC),
    onSecondary = Color(0xFF203529),
    secondaryContainer = Color(0xFF364B3F),
    onSecondaryContainer = Color(0xFFCFE9D8),
    tertiary = Color(0xFFA4CDDD),
    onTertiary = Color(0xFF053542),
    tertiaryContainer = Color(0xFF234C5A),
    onTertiaryContainer = Color(0xFFC0E9FA),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFDDE4DE),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFDDE4DE),
    surfaceVariant = Color(0xFF404943),
    onSurfaceVariant = Color(0xFFC0C9C1),
    outline = Color(0xFF8A938C),
    outlineVariant = Color(0xFF404943),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF171D19),
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF252B27),
    surfaceContainerHighest = Color(0xFF303632),
    inverseSurface = Color(0xFFDDE4DE),
    inverseOnSurface = Color(0xFF2C322E),
    inversePrimary = Color(0xFF1F6A4A),
)

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val LocalFontScaleMultiplier = staticCompositionLocalOf { 1f }
val LocalReducedMotion = staticCompositionLocalOf { false }

private fun buildExpressiveTypography(scale: Float): Typography {
    fun s(sp: Float) = (sp * scale).sp
    return Typography(
        displayLarge = TextStyle(
            fontSize = s(52f),
            lineHeight = s(60f),
            fontWeight = FontWeight.Normal,
            letterSpacing = (-0.25).sp,
        ),
        displayMedium = TextStyle(
            fontSize = s(40f),
            lineHeight = s(48f),
            fontWeight = FontWeight.Normal,
        ),
        displaySmall = TextStyle(
            fontSize = s(32f),
            lineHeight = s(40f),
            fontWeight = FontWeight.Medium,
        ),
        headlineLarge = TextStyle(
            fontSize = s(30f),
            lineHeight = s(38f),
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.25).sp,
        ),
        headlineMedium = TextStyle(
            fontSize = s(26f),
            lineHeight = s(34f),
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.15).sp,
        ),
        headlineSmall = TextStyle(
            fontSize = s(22f),
            lineHeight = s(28f),
            fontWeight = FontWeight.SemiBold,
        ),
        titleLarge = TextStyle(
            fontSize = s(21f),
            lineHeight = s(28f),
            fontWeight = FontWeight.SemiBold,
        ),
        titleMedium = TextStyle(
            fontSize = s(16f),
            lineHeight = s(22f),
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.1.sp,
        ),
        titleSmall = TextStyle(
            fontSize = s(14f),
            lineHeight = s(20f),
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.1.sp,
        ),
        bodyLarge = TextStyle(
            fontSize = s(16f),
            lineHeight = s(24f),
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.15.sp,
        ),
        bodyMedium = TextStyle(
            fontSize = s(14f),
            lineHeight = s(20f),
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.2.sp,
        ),
        bodySmall = TextStyle(
            fontSize = s(12f),
            lineHeight = s(16f),
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.3.sp,
        ),
        labelLarge = TextStyle(
            fontSize = s(14f),
            lineHeight = s(20f),
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.1.sp,
        ),
        labelMedium = TextStyle(
            fontSize = s(12f),
            lineHeight = s(16f),
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
        ),
        labelSmall = TextStyle(
            fontSize = s(11f),
            lineHeight = s(14f),
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
        ),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ContactsExpressiveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val config = context.config
    val useDynamicTheme = context.isDynamicTheme()
    val useAutoTheme = context.isAutoTheme()
    val useBlackTheme = context.isBlackAndWhiteTheme() && config.backgroundColor == android.graphics.Color.BLACK

    val useDark = when {
        useDynamicTheme || useAutoTheme -> darkTheme
        useBlackTheme -> true
        else -> {
            val bg = config.backgroundColor
            val red = android.graphics.Color.red(bg)
            val green = android.graphics.Color.green(bg)
            val blue = android.graphics.Color.blue(bg)
            val luminance = (0.299 * red + 0.587 * green + 0.114 * blue) / 255.0
            luminance < 0.5
        }
    }

    val useDynamic = dynamicColor &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        (useDynamicTheme || useAutoTheme)

    val baseScheme: ColorScheme = when {
        useDynamic && useDark -> dynamicDarkColorScheme(context)
        useDynamic && !useDark -> dynamicLightColorScheme(context)
        useDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val colorScheme = if (useBlackTheme && useDark) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0E120F),
            surfaceContainer = Color(0xFF141916),
            surfaceContainerHigh = Color(0xFF1D231F),
            surfaceContainerHighest = Color(0xFF272E29),
        )
    } else {
        baseScheme
    }

    val fontScale = when (config.fontSize) {
        FONT_SIZE_SMALL -> 0.90f
        FONT_SIZE_LARGE -> 1.12f
        FONT_SIZE_EXTRA_LARGE -> 1.25f
        else -> 1.0f
    }

    val reducedMotion = !context.areSystemAnimationsEnabled
    val motionScheme = if (reducedMotion) MotionScheme.standard() else MotionScheme.expressive()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDark
            insetsController.isAppearanceLightNavigationBars = !useDark
        }
    }

    CompositionLocalProvider(
        LocalFontScaleMultiplier provides fontScale,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
            shapes = ExpressiveShapes,
            typography = buildExpressiveTypography(fontScale),
            content = content,
        )
    }
}
