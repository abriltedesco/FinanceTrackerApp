package com.financetracker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.financetracker.R

/** Colores de "Diseño visual" que Material no tiene. */
object FinanceColors {
    val background = Color(0xFF0C1220)
    val surface = Color(0xFF161E30)
    val surface2 = Color(0xFF1F293D)
    val line = Color(0xFF2E3A52)
    val text = Color(0xFFEEF1F7)
    val muted = Color(0xFFA3ADC2)
    val primary = Color(0xFF6C9CE6)
    val onPrimary = Color(0xFF0A1530)
    val income = Color(0xFF5FCF98)
    val expense = Color(0xFFFF7F80)
    val saving = Color(0xFF78AEFB)
    val series = listOf(
        Color(0xFF5B9CF0),
        Color(0xFF4FC3C7),
        Color(0xFF8B7CF0),
        Color(0xFF8FC7FF),
        Color(0xFF3F6FC4),
        Color(0xFFB3A8FF),
        Color(0xFF7FA3B8),
    )

    val cardGradient = listOf(Color(0xFF1A2338), Color(0xFF141B2C))
    val mainCardGradient = listOf(Color(0xFF22335A), Color(0xFF161F35))
    val cardBorder = Color(0x12FFFFFF)

    val snackbar = Color(0xFFECEDEF)
    val onSnackbar = Color(0xFF17181B)
    val snackbarAction = Color(0xFF1F4F9E)
}

private val colors = darkColorScheme(
    primary = FinanceColors.primary,
    onPrimary = FinanceColors.onPrimary,
    primaryContainer = FinanceColors.primary,
    onPrimaryContainer = FinanceColors.onPrimary,
    secondary = FinanceColors.primary,
    onSecondary = FinanceColors.onPrimary,
    secondaryContainer = FinanceColors.surface2,
    onSecondaryContainer = FinanceColors.text,
    tertiary = FinanceColors.saving,
    onTertiary = FinanceColors.onPrimary,
    background = FinanceColors.background,
    onBackground = FinanceColors.text,
    surface = FinanceColors.background,
    onSurface = FinanceColors.text,
    surfaceVariant = FinanceColors.surface2,
    onSurfaceVariant = FinanceColors.muted,
    surfaceContainerLowest = FinanceColors.background,
    surfaceContainerLow = FinanceColors.surface,
    surfaceContainer = FinanceColors.surface2,
    surfaceContainerHigh = FinanceColors.surface2,
    surfaceContainerHighest = FinanceColors.surface2,
    outline = FinanceColors.line,
    outlineVariant = FinanceColors.line,
    error = FinanceColors.expense,
    onError = FinanceColors.onPrimary,
)

@OptIn(ExperimentalTextApi::class)
private val jakarta = FontFamily(
    listOf(
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.SemiBold,
        FontWeight.Bold,
        FontWeight.ExtraBold,
    ).map {
        Font(
            R.font.plus_jakarta_sans,
            weight = it,
            variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)),
        )
    },
)

private fun style(size: Int, weight: FontWeight) = TextStyle(
    fontFamily = jakarta,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * 1.4f).sp,
    fontFeatureSettings = "tnum",
)

// Solo existen cinco tamaños: 36, 28, 20, 16 y 13 sp.
private val typography = Typography(
    displayLarge = style(36, FontWeight.ExtraBold),
    displayMedium = style(36, FontWeight.ExtraBold),
    displaySmall = style(36, FontWeight.ExtraBold),
    headlineLarge = style(28, FontWeight.ExtraBold),
    headlineMedium = style(28, FontWeight.ExtraBold),
    headlineSmall = style(28, FontWeight.ExtraBold),
    titleLarge = style(20, FontWeight.SemiBold),
    titleMedium = style(16, FontWeight.SemiBold),
    titleSmall = style(16, FontWeight.SemiBold),
    bodyLarge = style(16, FontWeight.Normal),
    bodyMedium = style(16, FontWeight.Normal),
    bodySmall = style(13, FontWeight.Normal),
    labelLarge = style(16, FontWeight.SemiBold),
    labelMedium = style(13, FontWeight.Medium),
    labelSmall = style(13, FontWeight.Medium),
)

private val shapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FinanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
}
