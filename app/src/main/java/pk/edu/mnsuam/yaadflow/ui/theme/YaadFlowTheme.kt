package pk.edu.mnsuam.yaadflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pk.edu.mnsuam.yaadflow.model.ThemeMode

data class YaadFlowSemanticColors(
    val againFg: Color,
    val againBg: Color,
    val hardFg: Color,
    val hardBg: Color,
    val goodFg: Color,
    val goodBg: Color,
    val easyFg: Color,
    val easyBg: Color,
    val streakAmber: Color,
    val streakAmberBg: Color,
    val cardElevated: Color,
    val subtleBorder: Color,
    val mutedText: Color,
    val heatLevel0: Color,
    val heatLevel1: Color,
    val heatLevel2: Color,
    val heatLevel3: Color,
    val heatLevel4: Color,
    val heroStart: Color,
    val heroEnd: Color
)

private val LightSemantic = YaadFlowSemanticColors(
    againFg = Color(0xFFB9312B),
    againBg = Color(0xFFFBE9E8),
    hardFg = Color(0xFFB45309),
    hardBg = Color(0xFFFEF3E2),
    goodFg = Color(0xFF0F6A6B),
    goodBg = Color(0xFFE4F3F1),
    easyFg = Color(0xFF1D4ED8),
    easyBg = Color(0xFFEAF1FE),
    streakAmber = Color(0xFFD97706),
    streakAmberBg = Color(0xFFFEF3DC),
    cardElevated = Color(0xFFFFFFFF),
    subtleBorder = Color(0xFFE6E2D9),
    mutedText = Color(0xFF5F6664),
    heatLevel0 = Color(0xFFECE9E2),
    heatLevel1 = Color(0xFFB5DCDA),
    heatLevel2 = Color(0xFF6AB8B4),
    heatLevel3 = Color(0xFF2B8D8B),
    heatLevel4 = Color(0xFF0F5E5F),
    heroStart = Color(0xFF0D5C5D),
    heroEnd = Color(0xFF157E78)
)

private val DarkSemantic = YaadFlowSemanticColors(
    againFg = Color(0xFFFF8F8A),
    againBg = Color(0xFF3A1D1D),
    hardFg = Color(0xFFF5B861),
    hardBg = Color(0xFF352815),
    goodFg = Color(0xFF63CFCB),
    goodBg = Color(0xFF143130),
    easyFg = Color(0xFF8AB4FF),
    easyBg = Color(0xFF182942),
    streakAmber = Color(0xFFF59E0B),
    streakAmberBg = Color(0xFF332610),
    cardElevated = Color(0xFF171D24),
    subtleBorder = Color(0xFF28323D),
    mutedText = Color(0xFF9AA5B1),
    heatLevel0 = Color(0xFF1F2730),
    heatLevel1 = Color(0xFF164345),
    heatLevel2 = Color(0xFF1B696A),
    heatLevel3 = Color(0xFF2A9795),
    heatLevel4 = Color(0xFF5AD0CC),
    heroStart = Color(0xFF123B3E),
    heroEnd = Color(0xFF0F5C5B)
)

val LocalYaadColors = staticCompositionLocalOf { LightSemantic }

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0F6A6B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6EEEC),
    onPrimaryContainer = Color(0xFF0A393A),
    secondary = Color(0xFFD97706),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFEF0D6),
    onSecondaryContainer = Color(0xFF4F2B02),
    tertiary = Color(0xFF2563EB),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F6F2),
    onBackground = Color(0xFF162120),
    surface = Color(0xFFF7F6F2),
    onSurface = Color(0xFF162120),
    surfaceVariant = Color(0xFFEEECE5),
    onSurfaceVariant = Color(0xFF555E5C),
    outline = Color(0xFFCBC6BA),
    outlineVariant = Color(0xFFE6E2D9),
    error = Color(0xFFB9312B),
    onError = Color(0xFFFFFFFF)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF54C4C0),
    onPrimary = Color(0xFF052A2A),
    primaryContainer = Color(0xFF134142),
    onPrimaryContainer = Color(0xFFC0F1EF),
    secondary = Color(0xFFF5A623),
    onSecondary = Color(0xFF311B00),
    secondaryContainer = Color(0xFF3D2910),
    onSecondaryContainer = Color(0xFFFFE0A8),
    tertiary = Color(0xFF8AB4FF),
    onTertiary = Color(0xFF0C2347),
    background = Color(0xFF0D1117),
    onBackground = Color(0xFFECEFF2),
    surface = Color(0xFF0D1117),
    onSurface = Color(0xFFECEFF2),
    surfaceVariant = Color(0xFF1D242D),
    onSurfaceVariant = Color(0xFFA0ACB8),
    outline = Color(0xFF35414E),
    outlineVariant = Color(0xFF242D37),
    error = Color(0xFFFF8F8A),
    onError = Color(0xFF440B0A)
)

private val YaadFlowTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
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
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

private val YaadFlowShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YaadFlowTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(
        LocalYaadColors provides if (isDark) DarkSemantic else LightSemantic
    ) {
        MaterialTheme(
            colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
            typography = YaadFlowTypography,
            shapes = YaadFlowShapes,
            content = content
        )
    }
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF0F6A6B)): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)
