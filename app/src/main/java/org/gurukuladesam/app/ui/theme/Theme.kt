package org.gurukuladesam.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.gurukuladesam.app.data.model.ThemePref

val SacredCrimson = Color(0xFF7B1D26)
val DeepCrimson = Color(0xFF56121A)
val AntiqueGold = Color(0xFFC5921E)
val SoftGold = Color(0xFFF4C84A)
val SacredIvory = Color(0xFFFBF7EF)
val ParchmentCard = Color(0xFFFFFFFF)
val WarmBorder = Color(0xFFE7DEC9)
val DeepInk = Color(0xFF231817)
val MutedInk = Color(0xFF66564E)

val SanctuaryDark = Color(0xFF120C0F)
val SanctuarySurface = Color(0xFF1C1317)
val SanctuaryElevated = Color(0xFF261A20)
val SanctuaryBorder = Color(0xFF3E2C33)
val CreamText = Color(0xFFF8F1E4)
val SoftWarmText = Color(0xFFC9B8AA)

private val LightColors = lightColorScheme(
    primary = SacredCrimson,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6DFDE),
    onPrimaryContainer = DeepCrimson,
    secondary = AntiqueGold,
    onSecondary = Color(0xFF261409),
    secondaryContainer = Color(0xFFFAF0D3),
    onSecondaryContainer = Color(0xFF4A3100),
    tertiary = Color(0xFF1F6A4A),
    onTertiary = Color.White,
    background = SacredIvory,
    onBackground = DeepInk,
    surface = ParchmentCard,
    onSurface = DeepInk,
    surfaceVariant = Color(0xFFF2EADF),
    onSurfaceVariant = MutedInk,
    outline = WarmBorder
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE48992),
    onPrimary = Color(0xFF3C070E),
    primaryContainer = SacredCrimson,
    onPrimaryContainer = Color(0xFFFFE5E7),
    secondary = SoftGold,
    onSecondary = Color(0xFF2B1C00),
    secondaryContainer = Color(0xFF4B3708),
    onSecondaryContainer = Color(0xFFFFE9AE),
    tertiary = Color(0xFF6CD3A4),
    onTertiary = Color(0xFF003824),
    background = SanctuaryDark,
    onBackground = CreamText,
    surface = SanctuarySurface,
    onSurface = CreamText,
    surfaceVariant = SanctuaryElevated,
    onSurfaceVariant = SoftWarmText,
    outline = SanctuaryBorder
)

private val GkdTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun GuruKulaDesamTheme(
    themePref: ThemePref = ThemePref.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themePref) {
        ThemePref.DARK -> true
        ThemePref.LIGHT -> false
        ThemePref.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        typography = GkdTypography,
        content = content
    )
}
