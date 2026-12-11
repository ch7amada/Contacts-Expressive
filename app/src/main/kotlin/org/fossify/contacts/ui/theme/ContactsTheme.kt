package org.fossify.contacts.ui.theme

import android.app.Activity
import android.view.Window
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.fossify.commons.extensions.areSystemAnimationsEnabled
import org.fossify.commons.extensions.isCredentialStorageAvailable
import org.fossify.commons.helpers.FONT_SIZE_EXTRA_LARGE
import org.fossify.commons.helpers.FONT_SIZE_LARGE
import org.fossify.commons.helpers.FONT_SIZE_MEDIUM
import org.fossify.commons.helpers.FONT_SIZE_SMALL
import org.fossify.contacts.extensions.config
import org.fossify.contacts.helpers.ContactsAppearance

internal val LocalContactsAppearance = compositionLocalOf { ContactsAppearance() }
internal val LocalContactsDarkTheme = compositionLocalOf { false }
val LocalReducedMotion = staticCompositionLocalOf { false }

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

internal val ExpressiveHeroShape = RoundedCornerShape(
    topStart = 44.dp,
    topEnd = 20.dp,
    bottomEnd = 44.dp,
    bottomStart = 20.dp,
)

internal fun connectedRowShape(
    first: Boolean,
    last: Boolean,
    outerCorner: Dp = 24.dp,
    innerCorner: Dp = 6.dp,
): RoundedCornerShape {
    val top = if (first) outerCorner else innerCorner
    val bottom = if (last) outerCorner else innerCorner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

private fun buildExpressiveTypography(scale: Float): Typography = with(Typography()) {
    if (scale == 1f) return this
    fun TextStyle.scaled() = copy(fontSize = fontSize * scale, lineHeight = lineHeight * scale)
    copy(
        displayLarge = displayLarge.scaled(),
        displayMedium = displayMedium.scaled(),
        displaySmall = displaySmall.scaled(),
        headlineLarge = headlineLarge.scaled(),
        headlineMedium = headlineMedium.scaled(),
        headlineSmall = headlineSmall.scaled(),
        titleLarge = titleLarge.scaled(),
        titleMedium = titleMedium.scaled(),
        titleSmall = titleSmall.scaled(),
        bodyLarge = bodyLarge.scaled(),
        bodyMedium = bodyMedium.scaled(),
        bodySmall = bodySmall.scaled(),
        labelLarge = labelLarge.scaled(),
        labelMedium = labelMedium.scaled(),
        labelSmall = labelSmall.scaled(),
        displayLargeEmphasized = displayLargeEmphasized.scaled(),
        displayMediumEmphasized = displayMediumEmphasized.scaled(),
        displaySmallEmphasized = displaySmallEmphasized.scaled(),
        headlineLargeEmphasized = headlineLargeEmphasized.scaled(),
        headlineMediumEmphasized = headlineMediumEmphasized.scaled(),
        headlineSmallEmphasized = headlineSmallEmphasized.scaled(),
        titleLargeEmphasized = titleLargeEmphasized.scaled(),
        titleMediumEmphasized = titleMediumEmphasized.scaled(),
        titleSmallEmphasized = titleSmallEmphasized.scaled(),
        bodyLargeEmphasized = bodyLargeEmphasized.scaled(),
        bodyMediumEmphasized = bodyMediumEmphasized.scaled(),
        bodySmallEmphasized = bodySmallEmphasized.scaled(),
        labelLargeEmphasized = labelLargeEmphasized.scaled(),
        labelMediumEmphasized = labelMediumEmphasized.scaled(),
        labelSmallEmphasized = labelSmallEmphasized.scaled(),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ContactsExpressiveTheme(
    window: Window? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val preview = LocalInspectionMode.current
    val configuration = LocalConfiguration.current
    val systemDark = isSystemInDarkTheme()
    val config = remember(context, preview) {
        if (!preview && context.isCredentialStorageAvailable) context.config else null
    }
    var appearance by remember(config) { mutableStateOf(config?.appearance ?: ContactsAppearance()) }
    var fontSize by remember(config) { mutableIntStateOf(config?.fontSize ?: FONT_SIZE_MEDIUM) }
    var resumeCount by remember { mutableIntStateOf(0) }

    if (config != null) {
        DisposableEffect(config) {
            val stopObserving = config.observeAppearance { appearance = it }
            onDispose(stopObserving)
        }
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            appearance = config.appearance
            fontSize = config.fontSize
            resumeCount++
        }
    }

    val darkTheme = appearance.mode.isDark(systemDark)
    val colorScheme = remember(context, configuration, darkTheme, appearance.palette, resumeCount) {
        val base = context.contactsColorScheme(appearance.palette, darkTheme)
        base.copy(surface = lerp(base.surface, base.primary, 0.04f))
    }

    val fontScale = when (fontSize) {
        FONT_SIZE_SMALL -> 0.90f
        FONT_SIZE_LARGE -> 1.12f
        FONT_SIZE_EXTRA_LARGE -> 1.25f
        else -> 1.0f
    }

    val reducedMotion = !preview && !context.areSystemAnimationsEnabled
    val motionScheme = if (reducedMotion) MotionScheme.standard() else MotionScheme.expressive()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val targetWindow = window ?: (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(targetWindow, targetWindow.decorView).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalContactsAppearance provides appearance,
        LocalContactsDarkTheme provides darkTheme,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
            shapes = ExpressiveShapes,
            typography = remember(fontScale) { buildExpressiveTypography(fontScale) },
            content = content,
        )
    }
}
