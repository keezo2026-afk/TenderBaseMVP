@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tenderbase.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tenderbase.app.DeadlineTier

// ----------------------------------------------------------------------------
// TenderBase premium design system (2.0). Lavender/purple accent (#B47CFF),
// white surfaces, near-white background #F7F7F8, deep charcoal typography,
// generous radii and spacing. Purple is reserved for active/selected/CTA/
// saved/important states — never used as a wash.
// ----------------------------------------------------------------------------

// Core brand tokens
val Purple = Color(0xFFB47CFF)
val PurpleDark = Color(0xFF8A55E0)
val PurpleContainer = Color(0xFFF1E6FF)
val OnPurpleContainer = Color(0xFF3D1B75)

val Bg = Color(0xFFF7F7F8)
val Surface = Color(0xFFFFFFFF)
val SurfaceAlt = Color(0xFFF2F2F5)
val TextPrimary = Color(0xFF111111)
val TextSecondary = Color(0xFF686B73)
val TextTertiary = Color(0xFF9A9DA5)
val Border = Color(0xFFE7E7EB)

// Semantic
val Success = Color(0xFF2E9B5F)
val SuccessBg = Color(0xFFE5F4EB)
val Warning = Color(0xFFC5870B)
val WarningBg = Color(0xFFFFF3D6)
val Urgent = Color(0xFFD14343)
val UrgentBg = Color(0xFFFCE5E5)

private val LightColors = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = OnPurpleContainer,
    secondary = Color(0xFF6B6F78),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDEEF2),
    onSecondaryContainer = Color(0xFF1C1E24),
    tertiary = Success,
    onTertiary = Color.White,
    tertiaryContainer = SuccessBg,
    onTertiaryContainer = Color(0xFF0F4B2C),
    background = Bg,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceAlt,
    surfaceContainerHigh = Color(0xFFECECEF),
    surfaceContainerHighest = Color(0xFFE5E5E9),
    inverseSurface = TextPrimary,
    inverseOnSurface = Color.White,
    outline = Border,
    outlineVariant = Color(0xFFEFEEF2),
    error = Urgent,
    onError = Color.White,
    errorContainer = UrgentBg,
    onErrorContainer = Color(0xFF6A1717),
    scrim = Color(0x99000000),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC9A6FF),
    onPrimary = Color(0xFF2A0C5A),
    primaryContainer = Color(0xFF4A2F7A),
    onPrimaryContainer = Color(0xFFEFE3FF),
    secondary = Color(0xFFB4B8C1),
    onSecondary = Color(0xFF181A1F),
    secondaryContainer = Color(0xFF272A31),
    onSecondaryContainer = Color(0xFFE6E7EB),
    tertiary = Color(0xFF7ED3A2),
    onTertiary = Color(0xFF06331C),
    tertiaryContainer = Color(0xFF133E28),
    onTertiaryContainer = Color(0xFFDFF5E7),
    background = Color(0xFF0C0D10),
    onBackground = Color(0xFFF0F0F3),
    surface = Color(0xFF16171B),
    onSurface = Color(0xFFF0F0F3),
    surfaceVariant = Color(0xFF212328),
    onSurfaceVariant = Color(0xFFB7BAC2),
    surfaceContainer = Color(0xFF1C1E22),
    surfaceContainerHigh = Color(0xFF24262B),
    surfaceContainerHighest = Color(0xFF2E3037),
    inverseSurface = Color(0xFFF0F0F3),
    inverseOnSurface = Color(0xFF16171B),
    outline = Color(0xFF3C3F47),
    outlineVariant = Color(0xFF2A2C32),
    error = Color(0xFFFF9090),
    onError = Color(0xFF4F0B0B),
    errorContainer = Color(0xFF5E1919),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xCC000000),
)

/**
 * Deadline urgency tokens: text + icon + colour, never colour alone.
 * Contrast is tuned to be comfortably AA on the paired containers in both
 * themes (the UI always renders the label text on top of [bg]).
 */
data class UrgencyStyle(
    val bg: Color,
    val fg: Color,
    /** Accent bar/line colour used by deadline cards. */
    val accent: Color,
)

data class TbUrgency(
    val safe: UrgencyStyle,
    val upcoming: UrgencyStyle,
    val closingSoon: UrgencyStyle,
    val urgent: UrgencyStyle,
    val closed: UrgencyStyle,
    val none: UrgencyStyle,
) {
    fun styleOf(tier: DeadlineTier): UrgencyStyle = when (tier) {
        DeadlineTier.SAFE -> safe
        DeadlineTier.UPCOMING -> upcoming
        DeadlineTier.CLOSING_SOON -> closingSoon
        DeadlineTier.URGENT -> urgent
        DeadlineTier.CLOSED -> closed
        DeadlineTier.NONE -> none
    }
}

private val LightUrgency = TbUrgency(
    safe = UrgencyStyle(SuccessBg, Color(0xFF13643B), Success),
    upcoming = UrgencyStyle(WarningBg, Color(0xFF7A4F00), Warning),
    closingSoon = UrgencyStyle(Color(0xFFFFE7CC), Color(0xFF8A3B00), Color(0xFFC2410C)),
    urgent = UrgencyStyle(UrgentBg, Color(0xFF8A1C1C), Urgent),
    closed = UrgencyStyle(Color(0xFFEFEFF2), Color(0xFF63666E), Color(0xFF9A9DA5)),
    none = UrgencyStyle(SurfaceAlt, TextSecondary, TextTertiary),
)

private val DarkUrgency = TbUrgency(
    safe = UrgencyStyle(Color(0xFF123123), Color(0xFF8BE0B4), Color(0xFF3EBA74)),
    upcoming = UrgencyStyle(Color(0xFF3A2B10), Color(0xFFFFD08A), Color(0xFFE0A147)),
    closingSoon = UrgencyStyle(Color(0xFF3E2614), Color(0xFFFFB68C), Color(0xFFFF9A5C)),
    urgent = UrgencyStyle(Color(0xFF451A16), Color(0xFFFFB4AC), Color(0xFFFF6B5E)),
    closed = UrgencyStyle(Color(0xFF23262C), Color(0xFF9BA0AB), Color(0xFF5C6170)),
    none = UrgencyStyle(Color(0xFF1C1E22), Color(0xFF8B909C), Color(0xFF555965)),
)

val LocalTbUrgency: ProvidableCompositionLocal<TbUrgency> =
    staticCompositionLocalOf { LightUrgency }

// ----------------------------------------------------------------------------
// Spacing / corner radius / icon sizes — the 8dp system with generous
// whitespace aligned to the premium 2.0 visual language.
// ----------------------------------------------------------------------------

object TbDimens {
    val spaceNone = 0.dp
    val spaceXs = 4.dp
    val spaceSm = 8.dp
    val spaceMd = 12.dp
    val spaceLg = 16.dp
    val spaceXl = 20.dp
    val spaceXxl = 24.dp
    val spaceXxxl = 32.dp
    val spaceHuge = 48.dp

    val screenHMargin = 20.dp

    val iconSm = 18.dp
    val iconMd = 22.dp
    val iconLg = 26.dp
    val iconXl = 32.dp

    val touchMin = 48.dp

    // Premium 2026 rounded corners
    val cardCorner = 22.dp
    val buttonCorner = 16.dp
    val searchCorner = 20.dp
    val pillCorner = 24.dp
    val sheetCorner = 28.dp

    val cardPaddingH = 18.dp
    val cardPaddingV = 16.dp
}

private val TbShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(TbDimens.buttonCorner),
    large = androidx.compose.foundation.shape.RoundedCornerShape(TbDimens.cardCorner),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(TbDimens.sheetCorner),
)

/**
 * Premium 2.0 type scale — large, bold, high-contrast hierarchy in the style
 * of modern consumer/professional apps (Notion/Liners/Linear). All styles
 * respect dynamic font scaling.
 */
private val TbTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
    ),
)

/**
 * The one app theme.
 */
@Composable
fun TenderBaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val urgency = if (darkTheme) DarkUrgency else LightUrgency
    androidx.compose.runtime.CompositionLocalProvider(LocalTbUrgency provides urgency) {
        MaterialTheme(
            colorScheme = colors,
            typography = TbTypography,
            shapes = TbShapes,
            content = content,
        )
    }
}
