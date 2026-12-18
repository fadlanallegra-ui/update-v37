package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

import androidx.compose.ui.graphics.luminance

object AppThemeState {
    var currentAccentColor: Color by mutableStateOf(Color(0xFF2F70F2))
    var currentThemeName: String by mutableStateOf("Money Tracker Blue")
    var isDarkMode: Boolean by mutableStateOf(true)
}

data class ThemeColorOption(
    val name: String,
    val group: String,
    val color: Color
)

val ThemeColorGroups: List<Pair<String, List<ThemeColorOption>>> = listOf(
    "ALAM" to listOf(
        ThemeColorOption("Hijau Hutan", "ALAM", Color(0xFF426B49)),
        ThemeColorOption("Zamrud", "ALAM", Color(0xFF4E8865)),
        ThemeColorOption("Hijau Mint", "ALAM", Color(0xFF31A266)),
        ThemeColorOption("Hijau Giok", "ALAM", Color(0xFF10A37F)),
        ThemeColorOption("Toska", "ALAM", Color(0xFF009992)),
        ThemeColorOption("Sian", "ALAM", Color(0xFF00ACC1))
    ),
    "PROFESIONAL" to listOf(
        ThemeColorOption("Biru Dongker", "PROFESIONAL", Color(0xFF1E40AF)),
        ThemeColorOption("Nila", "PROFESIONAL", Color(0xFF4F5FEF)),
        ThemeColorOption("Biru Langit", "PROFESIONAL", Color(0xFF4F7DF3))
    ),
    "PREMIUM" to listOf(
        ThemeColorOption("Ungu Violet", "PREMIUM", Color(0xFF6D28D9)),
        ThemeColorOption("Ungu Anggrek", "PREMIUM", Color(0xFF7C3AED)),
        ThemeColorOption("Ungu Lavender", "PREMIUM", Color(0xFFA855F7))
    ),
    "BERANI" to listOf(
        ThemeColorOption("Merah Mawar", "BERANI", Color(0xFFE11D48)),
        ThemeColorOption("Merah Muda", "BERANI", Color(0xFFEC4899)),
        ThemeColorOption("Magenta", "BERANI", Color(0xFFF43F5E)),
        ThemeColorOption("Merah Krimson", "BERANI", Color(0xFFEF4444))
    ),
    "HANGAT" to listOf(
        ThemeColorOption("Oranye Terbakar", "HANGAT", Color(0xFFEA580C)),
        ThemeColorOption("Oranye", "HANGAT", Color(0xFFF97316)),
        ThemeColorOption("Kuning Amber", "HANGAT", Color(0xFFF59E0B)),
        ThemeColorOption("Kuning Bunga Matahari", "HANGAT", Color(0xFFEAB308))
    ),
    "KLASIK" to listOf(
        ThemeColorOption("Abu Arang", "KLASIK", Color(0xFF475569)),
        ThemeColorOption("Abu Baja", "KLASIK", Color(0xFF64748B)),
        ThemeColorOption("Abu Batu", "KLASIK", Color(0xFF788496)),
        ThemeColorOption("Abu Perak", "KLASIK", Color(0xFF94A3B8))
    ),
    "TANAH" to listOf(
        ThemeColorOption("Kopi", "TANAH", Color(0xFF7C4A2D)),
        ThemeColorOption("Perunggu", "TANAH", Color(0xFF9A5B25)),
        ThemeColorOption("Tembaga", "TANAH", Color(0xFFC26427))
    )
)

// Flattened list preserved for compatibility
val AvailableThemePalettes: List<Pair<String, Color>> =
    ThemeColorGroups.flatMap { (_, items) -> items.map { it.name to it.color } }

private val LegacyThemeColors = mapOf(
    "money tracker blue" to Color(0xFF2F70F2),
    "fintrack blue" to Color(0xFF2F70F2),
    "hijau sage" to Color(0xFF6B8E74),
    "zamrud emerald" to Color(0xFF10B981),
    "ungu royal" to Color(0xFF8B5CF6),
    "amber sunset" to Color(0xFFF59E0B),
    "koral merah" to Color(0xFFF43F5E),
    "teal bahari" to Color(0xFF14B8A6),
    "cyan electric" to Color(0xFF06B6D4),
    "rose gold" to Color(0xFFEC4899),
    "indigo midnight" to Color(0xFF6366F1),
    "oranye terakota" to Color(0xFFEA580C),
    "merah ruby" to Color(0xFFE11D48),
    "lavender pastel" to Color(0xFFA855F7),
    "biru laut dalam" to Color(0xFF0284C7),
    "emas mewah" to Color(0xFFD97706),
    "magenta neon" to Color(0xFFD946EF),
    "hitam monokrom" to Color(0xFF475569)
)

fun getThemeColorByName(name: String): Color {
    val key = name.trim().lowercase()
    ThemeColorGroups.forEach { (_, items) ->
        items.find { it.name.equals(name, ignoreCase = true) }?.let { return it.color }
    }
    return LegacyThemeColors[key] ?: Color(0xFF2F70F2)
}

fun findThemeColorOption(name: String): ThemeColorOption {
    ThemeColorGroups.forEach { (_, items) ->
        items.find { it.name.equals(name, ignoreCase = true) }?.let { return it }
    }
    return ThemeColorOption(
        name = name.ifBlank { "Money Tracker Blue" },
        group = "KLASIK",
        color = getThemeColorByName(name)
    )
}

fun contrastingContentColor(backgroundColor: Color): Color {
    return if (backgroundColor.luminance() > 0.42f) Color(0xFF0F172A) else Color.White
}

// Background and Surface Colors (#1B1B1B Base Dark Background, Slightly Lighter Dark Gray for Cards and Toolbars)
val DarkBackground: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF1B1B1B) else Color(0xFFFFFFFF)

val DarkSurface: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF20232A) else Color(0xFFFFFFFF)

val DarkSurfaceElevated: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF282C35) else Color(0xFFF1F5F9)

val DarkSurfaceVariant: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF323640) else Color(0xFFE2E8F0)

val DarkCardBorder: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF3B404D) else Color(0xFFE2E8F0)

val DarkCardSubtle: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF242730) else Color(0xFFF8FAFC)

// Dynamic Accent Colors reflecting current selected theme
val AccentBlue: Color
    get() = AppThemeState.currentAccentColor

val AccentBlueBright: Color
    get() = AppThemeState.currentAccentColor

val AccentBlueDark: Color
    get() = AppThemeState.currentAccentColor.copy(alpha = 0.6f)

val AccentBlueContainer: Color
    get() = AppThemeState.currentAccentColor.copy(alpha = 0.2f)

// Financial Indicators
val IncomeGreen = Color(0xFF22C55E)
val IncomeGreenDark = Color(0xFF166534)
val IncomeGreenSoft = Color(0x2622C55E)

val ExpenseRed = Color(0xFFF43F5E)
val ExpenseRedDark = Color(0xFF9F1239)
val ExpenseRedSoft = Color(0x26F43F5E)

val ExpenseHeatTile: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF2E1A22) else Color(0xFFFEE2E2)

val ExpenseHeatTileActive: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF451E28) else Color(0xFFFECACA)

// Gamification / Warning Colors
val TrophyYellow = Color(0xFFF59E0B)
val TrophyYellowLight = Color(0xFFFBBF24)
val TrophyYellowSoft = Color(0x33F59E0B)

// Adaptive Text Colors (Crisp White in Dark Mode, Deep Slate in Light Mode)
val TextWhite: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)

val TextMuted: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)

val TextSubtle: Color
    get() = if (AppThemeState.isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8)

// Net Worth Segment Colors
val SegmentAccountBlue = Color(0xFF38BDF8)
val SegmentAssetGreen = Color(0xFF34D399)
val SegmentDebtRed = Color(0xFFF87171)

// Dynamic Top Header Background (Solid #1B1B1B in Dark Mode, Soft Tone in Light Mode)
fun getTopHeaderGradient(themeColor: Color = AccentBlue): Brush {
    return if (AppThemeState.isDarkMode) {
        SolidColor(Color(0xFF1B1B1B))
    } else {
        Brush.verticalGradient(
            colors = listOf(
                themeColor.copy(alpha = 0.08f),
                Color(0xFFFFFFFF),
                Color(0xFFFFFFFF)
            )
        )
    }
}

// Dynamic Balance Card Gradient tailored to selected Theme Color and Dark/Light Mode
fun getBalanceCardGradient(themeColor: Color = AccentBlue, isDark: Boolean = AppThemeState.isDarkMode): Brush {
    return if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(
                    red = (themeColor.red * 0.28f + 0.04f).coerceIn(0f, 1f),
                    green = (themeColor.green * 0.28f + 0.04f).coerceIn(0f, 1f),
                    blue = (themeColor.blue * 0.28f + 0.06f).coerceIn(0f, 1f),
                    alpha = 1f
                ),
                Color(
                    red = (themeColor.red * 0.60f).coerceIn(0f, 1f),
                    green = (themeColor.green * 0.60f).coerceIn(0f, 1f),
                    blue = (themeColor.blue * 0.60f).coerceIn(0f, 1f),
                    alpha = 1f
                ),
                Color(
                    red = (themeColor.red * 0.32f + 0.03f).coerceIn(0f, 1f),
                    green = (themeColor.green * 0.32f + 0.03f).coerceIn(0f, 1f),
                    blue = (themeColor.blue * 0.32f + 0.05f).coerceIn(0f, 1f),
                    alpha = 1f
                )
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                themeColor,
                Color(
                    red = (themeColor.red * 0.85f).coerceIn(0f, 1f),
                    green = (themeColor.green * 0.85f).coerceIn(0f, 1f),
                    blue = (themeColor.blue * 0.85f).coerceIn(0f, 1f),
                    alpha = 1f
                ),
                Color(
                    red = (themeColor.red * 0.70f).coerceIn(0f, 1f),
                    green = (themeColor.green * 0.70f).coerceIn(0f, 1f),
                    blue = (themeColor.blue * 0.70f).coerceIn(0f, 1f),
                    alpha = 1f
                )
            )
        )
    }
}
