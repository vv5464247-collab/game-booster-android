package com.gamebooster.presentation.theme

import androidx.compose.ui.graphics.graphicsLayer

import android.app.Activity
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

// Cyberpunk Color Scheme
private val DarkColorScheme = darkColorScheme(
    primary = CyberpunkColors.PrimaryNeon,
    primaryContainer = CyberpunkColors.PrimaryNeonDim,
    secondary = CyberpunkColors.SecondaryNeon,
    secondaryContainer = CyberpunkColors.SecondaryNeonDim,
    tertiary = CyberpunkColors.AccentGreen,
    tertiaryContainer = CyberpunkColors.AccentGreenDim,
    error = CyberpunkColors.AccentRed,
    errorContainer = CyberpunkColors.AccentRedDim,
    background = CyberpunkColors.Background,
    surface = CyberpunkColors.Surface,
    surfaceVariant = CyberpunkColors.SurfaceVariant,
    onPrimary = CyberpunkColors.TextOnNeon,
    onSecondary = CyberpunkColors.TextOnNeon,
    onTertiary = CyberpunkColors.TextOnNeon,
    onError = CyberpunkColors.TextOnNeon,
    onBackground = CyberpunkColors.TextPrimary,
    onSurface = CyberpunkColors.TextPrimary,
    onSurfaceVariant = CyberpunkColors.TextSecondary,
    outline = CyberpunkColors.CardBorder,
    outlineVariant = CyberpunkColors.GlassBorder,
    inverseSurface = CyberpunkColors.Background,
    inverseOnSurface = CyberpunkColors.TextPrimary,
    inversePrimary = CyberpunkColors.PrimaryNeon,
    scrim = Color.Black,
    surfaceTint = CyberpunkColors.PrimaryNeon
)

@Composable
fun CyberpunkTheme(
    darkTheme: Boolean = true, // Force dark theme for cyberpunk aesthetic
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    // Set system bar colors
    SideEffect {
        val activity = findActivity(context)
        activity?.let { setSystemBarColors(it) }
    }

    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = CyberpunkTypography.toMaterialTypography(),
        shapes = CyberpunkShapes.toMaterialShapes(),
        content = { content() }
    )
}

// Helper to find Activity from Context
private fun findActivity(context: Context): Activity? {
    var currentContext = context
    while (currentContext is android.content.ContextWrapper) {
        if (currentContext is Activity) return currentContext
        currentContext = currentContext.baseContext
    }
    return null
}

// Set system bar colors to match theme
private fun setSystemBarColors(activity: Activity) {
    val window = activity.window
    WindowCompat.setDecorFitsSystemWindows(window, false)

    val controller = WindowInsetsControllerCompat(window, window.decorView)
    controller.isAppearanceLightStatusBars = false
    controller.isAppearanceLightNavigationBars = false

    window.statusBarColor = CyberpunkColors.Background.toArgb()
    window.navigationBarColor = CyberpunkColors.Background.toArgb()
}

// Extension functions for Material3 integration
private fun CyberpunkTypography.toMaterialTypography() = androidx.compose.material3.Typography(
    displayLarge = DisplayLarge,
    displayMedium = DisplayMedium,
    displaySmall = DisplaySmall,
    headlineLarge = HeadlineLarge,
    headlineMedium = HeadlineMedium,
    headlineSmall = HeadlineSmall,
    titleLarge = TitleLarge,
    titleMedium = TitleMedium,
    titleSmall = TitleSmall,
    bodyLarge = BodyLarge,
    bodyMedium = BodyMedium,
    bodySmall = BodySmall,
    labelLarge = LabelLarge,
    labelMedium = LabelMedium,
    labelSmall = LabelSmall
)

private fun CyberpunkShapes.toMaterialShapes() = androidx.compose.material3.Shapes(
    extraSmall = Small,
    small = Medium,
    medium = Large,
    large = ExtraLarge,
    extraLarge = ExtraLarge
)

// Custom composables for cyberpunk effects
@Composable
fun NeonGlow(
    color: Color = CyberpunkColors.PrimaryNeon,
    radius: Float = 20f,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.Box(
        modifier = androidx.compose.ui.Modifier
            .graphicsLayer {
                this.shadowElevation = 0f
                // Note: Compose doesn't have direct glow support yet
                // This would need a custom draw modifier or canvas
            }
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    elevation: Float = 0f,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Card(
        modifier = modifier
            .background(CyberpunkColors.GlassBackground)
            .border(
                width = 1.dp,
                color = CyberpunkColors.GlassBorder
            ),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = CyberpunkColors.CardBackground,
            contentColor = CyberpunkColors.TextPrimary
        ),
        shape = CyberpunkShapes.CyberCard,
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = elevation.dp)
    ) {
        content()
    }
}

@Composable
fun NeonButton(
    onClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    enabled: Boolean = true,
    colors: androidx.compose.material3.ButtonColors = androidx.compose.material3.ButtonDefaults.buttonColors(
        containerColor = CyberpunkColors.PrimaryNeon,
        contentColor = CyberpunkColors.TextOnNeon,
        disabledContainerColor = CyberpunkColors.TextMuted.copy(alpha = 0.3f),
        disabledContentColor = CyberpunkColors.TextMuted.copy(alpha = 0.5f)
    ),
    shape: androidx.compose.ui.graphics.Shape = CyberpunkShapes.CyberButton,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        enabled = enabled,
        colors = colors,
        shape = shape,
        content = { content() }
    )
}

@Composable
fun NeonOutlineButton(
    onClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    enabled: Boolean = true,
    borderColor: Color = CyberpunkColors.PrimaryNeon,
    contentColor: Color = CyberpunkColors.PrimaryNeon,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().padding(vertical = 16.dp),
        enabled = enabled,
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor,
            disabledContentColor = CyberpunkColors.TextMuted.copy(alpha = 0.5f),
        ),
        shape = CyberpunkShapes.CyberButton,
        border = androidx.compose.foundation.BorderStroke(2.dp, borderColor),
        content = { content() }
    )
}
