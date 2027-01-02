package org.gurukuladesam.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.gurukuladesam.app.data.model.ThemePref

// Legacy constants kept for any existing imports
val SacredCrimson = Color(0xFF6D28D9)
val DeepCrimson = Color(0xFFDB2777)
val AntiqueGold = Color(0xFF7C3AED)
val SoftGold = Color(0xFFF472B6)

enum class GkdPaletteId(
    val key: String,
    val displayName: String,
    val shortTag: String,
    val userSelectable: Boolean
) {
    AURORA_LOTUS("aurora_lotus", "Aurora Lotus", "#01 Violet & Rose", true),
    SUNRISE_TEMPLE("sunrise_temple", "Sunrise Temple", "#04 Peach & Lavender", true),
    EMERALD_SANCTUARY("emerald_sanctuary", "Emerald Sanctuary", "#06 Jade & Mint", true),
    SILK_BERRY("silk_berry", "Silk Berry", "#07 Plum & Coral", true),
    SKY_LAGOON("sky_lagoon", "Sky Lagoon", "#10 Cerulean & Aqua", true),
    TERRACOTTA_GLOW("terracotta_glow", "Terracotta Glow", "#11 Coral & Sage", true),
    // Content-suited page mood palettes
    PEACOCK_PRISM("peacock_prism", "Peacock Prism", "#03 Teal & Sapphire", false),
    OBSIDIAN_SAFFRON("obsidian_saffron", "Obsidian Saffron", "#02 Amber & Coral", false),
    COSMIC_NEEL("cosmic_neel", "Cosmic Neel", "#05 Indigo & Cyan", false),
    MIDNIGHT_AMETHYST("midnight_amethyst", "Midnight Amethyst", "#09 Orchid & Gold", false);

    companion object {
        val selectablePresets: List<GkdPaletteId> = entries.filter { it.userSelectable }
        fun fromKey(key: String?): GkdPaletteId = entries.firstOrNull { it.key == key } ?: AURORA_LOTUS
    }
}

data class GkdVisualPalette(
    val id: GkdPaletteId,
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val orb1: Color,
    val orb2: Color,
    val orb3: Color,
    val accent1: Color,
    val accent2: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val navBg: Color,
    val ink: Color,
    val muted: Color,
    val secondaryBg: Color
) {
    val accentBrush: Brush
        get() = Brush.horizontalGradient(listOf(accent1, accent2))
}

fun paletteFor(id: GkdPaletteId): GkdVisualPalette = when (id) {
    GkdPaletteId.AURORA_LOTUS -> GkdVisualPalette(
        id = id, isDark = false,
        bgTop = Color(0xFFF7F8FF), bgBottom = Color(0xFFEFECFF),
        orb1 = Color(0x55A78BFA), orb2 = Color(0x48F472B6), orb3 = Color(0x4038BDF8),
        accent1 = Color(0xFF6D28D9), accent2 = Color(0xFFDB2777),
        cardBg = Color(0xDCFFFFFF), cardBorder = Color(0xFFDCD4FA),
        navBg = Color(0xECFFFFFF), ink = Color(0xFF18142C), muted = Color(0xFF605C7C),
        secondaryBg = Color(0xFFF3ECFF)
    )
    GkdPaletteId.SUNRISE_TEMPLE -> GkdVisualPalette(
        id = id, isDark = false,
        bgTop = Color(0xFFFFF7F1), bgBottom = Color(0xFFFCEBF4),
        orb1 = Color(0x55FB923C), orb2 = Color(0x4CF472B6), orb3 = Color(0x42C084FC),
        accent1 = Color(0xFFEA580C), accent2 = Color(0xFFDB2777),
        cardBg = Color(0xDCFFFFFF), cardBorder = Color(0xFFF8D8CC),
        navBg = Color(0xEEFFFCFA), ink = Color(0xFF2C1816), muted = Color(0xFF785652),
        secondaryBg = Color(0xFFFFEFE6)
    )
    GkdPaletteId.EMERALD_SANCTUARY -> GkdVisualPalette(
        id = id, isDark = false,
        bgTop = Color(0xFFF1FCF7), bgBottom = Color(0xFFE2F7EF),
        orb1 = Color(0x5210B981), orb2 = Color(0x4234D399), orb3 = Color(0x3CFACC15),
        accent1 = Color(0xFF059669), accent2 = Color(0xFF0D9488),
        cardBg = Color(0xDEFFFFFF), cardBorder = Color(0xFFC4E8D8),
        navBg = Color(0xEEFCFFFD), ink = Color(0xFF102A22), muted = Color(0xFF4A7262),
        secondaryBg = Color(0xFFE5F9F0)
    )
    GkdPaletteId.SILK_BERRY -> GkdVisualPalette(
        id = id, isDark = false,
        bgTop = Color(0xFFFCF8FC), bgBottom = Color(0xFFF8ECF6),
        orb1 = Color(0x4CD946EF), orb2 = Color(0x48F43F5E), orb3 = Color(0x3CFB923C),
        accent1 = Color(0xFFC026D3), accent2 = Color(0xFFE11D48),
        cardBg = Color(0xDEFFFFFF), cardBorder = Color(0xFFF0D2EA),
        navBg = Color(0xEEFFFCFF), ink = Color(0xFF2A1026), muted = Color(0xFF784C6C),
        secondaryBg = Color(0xFFFAEAF7)
    )
    GkdPaletteId.SKY_LAGOON -> GkdVisualPalette(
        id = id, isDark = false,
        bgTop = Color(0xFFF0FAFF), bgBottom = Color(0xFFE0F4FC),
        orb1 = Color(0x520EA5E9), orb2 = Color(0x4C2DD4BF), orb3 = Color(0x366366F1),
        accent1 = Color(0xFF0284C7), accent2 = Color(0xFF0D9488),
        cardBg = Color(0xE0FFFFFF), cardBorder = Color(0xFFBAE2F4),
        navBg = Color(0xEFFAFEFF), ink = Color(0xFF0C2636), muted = Color(0xFF426C82),
        secondaryBg = Color(0xFFE2F5FE)
    )
    GkdPaletteId.TERRACOTTA_GLOW -> GkdVisualPalette(
        id = id, isDark = false,
        bgTop = Color(0xFFFEF9F4), bgBottom = Color(0xFFF5F0E8),
        orb1 = Color(0x4EEA6C4C), orb2 = Color(0x42F5B041), orb3 = Color(0x425C9A7E),
        accent1 = Color(0xFFCE4E30), accent2 = Color(0xFF408062),
        cardBg = Color(0xE0FFFFFF), cardBorder = Color(0xFFE8D8CC),
        navBg = Color(0xEEFFFCF8), ink = Color(0xFF2C1C16), muted = Color(0xFF745A4E),
        secondaryBg = Color(0xFFFBF0E6)
    )
    GkdPaletteId.PEACOCK_PRISM -> GkdVisualPalette(
        id = id, isDark = true,
        bgTop = Color(0xFF07161E), bgBottom = Color(0xFF0A2430),
        orb1 = Color(0x5C14B8A6), orb2 = Color(0x523B82F6), orb3 = Color(0x32FACC15),
        accent1 = Color(0xFF2DD4BF), accent2 = Color(0xFF38BDF8),
        cardBg = Color(0xD4122E3C), cardBorder = Color(0xFF2E687C),
        navBg = Color(0xEE091C26), ink = Color(0xFFEEFCFC), muted = Color(0xFF9ACAD4),
        secondaryBg = Color(0xFF123646)
    )
    GkdPaletteId.OBSIDIAN_SAFFRON -> GkdVisualPalette(
        id = id, isDark = true,
        bgTop = Color(0xFF0C0C12), bgBottom = Color(0xFF16101C),
        orb1 = Color(0x52F59E0B), orb2 = Color(0x44F43F5E), orb3 = Color(0x348B5CF6),
        accent1 = Color(0xFFFB923C), accent2 = Color(0xFFF43F5E),
        cardBg = Color(0xD81C1C26), cardBorder = Color(0xFF443C52),
        navBg = Color(0xF012121A), ink = Color(0xFFF8F6FC), muted = Color(0xFFACA6BC),
        secondaryBg = Color(0xFF241C2B)
    )
    GkdPaletteId.COSMIC_NEEL -> GkdVisualPalette(
        id = id, isDark = true,
        bgTop = Color(0xFF080B1A), bgBottom = Color(0xFF121634),
        orb1 = Color(0x646366F1), orb2 = Color(0x5206B6D4), orb3 = Color(0x38EC4899),
        accent1 = Color(0xFF60A5FA), accent2 = Color(0xFF22D3EE),
        cardBg = Color(0xD8161C3A), cardBorder = Color(0xFF404E8C),
        navBg = Color(0xF00B0F22), ink = Color(0xFFF0F5FF), muted = Color(0xFFA0AEDA),
        secondaryBg = Color(0xFF1B244B)
    )
    GkdPaletteId.MIDNIGHT_AMETHYST -> GkdVisualPalette(
        id = id, isDark = true,
        bgTop = Color(0xFF120A1E), bgBottom = Color(0xFF221034),
        orb1 = Color(0x5AC084FC), orb2 = Color(0x46EC4899), orb3 = Color(0x3CFBBF24),
        accent1 = Color(0xFFC084FC), accent2 = Color(0xFFFBBF24),
        cardBg = Color(0xD428183E), cardBorder = Color(0xFF62408A),
        navBg = Color(0xF0160C24), ink = Color(0xFFFAF4FF), muted = Color(0xFFC0ACD8),
        secondaryBg = Color(0xFF331D50)
    )
}

fun pageMoodForTab(
    tabIndex: Int,
    userPalette: GkdPaletteId,
    adaptiveMoods: Boolean
): GkdPaletteId {
    if (!adaptiveMoods) return userPalette
    return when (tabIndex) {
        0 -> userPalette                     // Home: User's chosen favorite (default #01 Aurora Lotus)
        1 -> GkdPaletteId.SUNRISE_TEMPLE     // Library: Warm bookshop glow (#04)
        2 -> GkdPaletteId.PEACOCK_PRISM      // Media Hub: Jewel dark cinema/music (#03)
        3 -> GkdPaletteId.EMERALD_SANCTUARY  // Courses & 1,008 Chanting: Calm wellness (#06)
        4 -> GkdPaletteId.SKY_LAGOON         // Explore & Settings: Airy aqua (#10)
        else -> userPalette
    }
}

val LocalGkdPalette = staticCompositionLocalOf { paletteFor(GkdPaletteId.AURORA_LOTUS) }

private val GkdTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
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
        fontWeight = FontWeight.SemiBold,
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
    paletteId: GkdPaletteId = GkdPaletteId.AURORA_LOTUS,
    content: @Composable () -> Unit
) {
    val forceDark = themePref == ThemePref.DARK
    val effectiveId = when {
        forceDark && !paletteFor(paletteId).isDark -> GkdPaletteId.COSMIC_NEEL
        themePref == ThemePref.LIGHT && paletteFor(paletteId).isDark -> GkdPaletteId.AURORA_LOTUS
        themePref == ThemePref.SYSTEM && isSystemInDarkTheme() && !paletteFor(paletteId).isDark -> GkdPaletteId.MIDNIGHT_AMETHYST
        else -> paletteId
    }
    val pal = paletteFor(effectiveId)

    val colors = if (pal.isDark) {
        darkColorScheme(
            primary = pal.accent1,
            onPrimary = Color(0xFF0A0F1A),
            primaryContainer = pal.secondaryBg,
            onPrimaryContainer = pal.ink,
            secondary = pal.accent2,
            onSecondary = Color(0xFF0A0F1A),
            secondaryContainer = pal.secondaryBg,
            onSecondaryContainer = pal.ink,
            background = Color.Transparent,
            onBackground = pal.ink,
            surface = pal.cardBg,
            onSurface = pal.ink,
            surfaceVariant = pal.secondaryBg,
            onSurfaceVariant = pal.muted,
            outline = pal.cardBorder
        )
    } else {
        lightColorScheme(
            primary = pal.accent1,
            onPrimary = Color.White,
            primaryContainer = pal.secondaryBg,
            onPrimaryContainer = pal.accent1,
            secondary = pal.accent2,
            onSecondary = Color.White,
            secondaryContainer = pal.secondaryBg,
            onSecondaryContainer = pal.ink,
            background = Color.Transparent,
            onBackground = pal.ink,
            surface = pal.cardBg,
            onSurface = pal.ink,
            surfaceVariant = pal.secondaryBg,
            onSurfaceVariant = pal.muted,
            outline = pal.cardBorder
        )
    }

    CompositionLocalProvider(LocalGkdPalette provides pal) {
        MaterialTheme(
            colorScheme = colors,
            typography = GkdTypography,
            content = content
        )
    }
}

@Composable
fun GkdAmbientBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val pal = LocalGkdPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(pal.bgTop, pal.bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pal.orb1, Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.10f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.14f, size.height * 0.10f),
                radius = size.width * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pal.orb2, Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.24f),
                    radius = size.width * 0.66f
                ),
                center = Offset(size.width * 0.90f, size.height * 0.24f),
                radius = size.width * 0.66f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pal.orb3, Color.Transparent),
                    center = Offset(size.width * 0.28f, size.height * 0.80f),
                    radius = size.width * 0.82f
                ),
                center = Offset(size.width * 0.28f, size.height * 0.80f),
                radius = size.width * 0.82f
            )
        }
        content()
    }
}
