package com.memories.widget.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Rose = Color(0xFF7D4E57)
private val RoseLight = Color(0xFFFFB2BD)
private val Ink = Color(0xFF22191B)
private val Paper = Color(0xFFFFF8F6)

private val LightScheme = lightColorScheme(
    primary = Rose,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9DD),
    onPrimaryContainer = Color(0xFF31101A),
    secondary = Color(0xFF75565C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9DE),
    onSecondaryContainer = Color(0xFF2C141A),
    tertiary = Color(0xFF7B5738),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDDB9),
    onTertiaryContainer = Color(0xFF2C1600),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF2DDE0),
    onSurfaceVariant = Color(0xFF514447),
    outline = Color(0xFF837377),
    outlineVariant = Color(0xFFD5C2C5),
    scrim = Color.Black,
    inverseSurface = Color(0xFF382E30),
    inverseOnSurface = Color(0xFFFFEDEF),
    inversePrimary = RoseLight,
    surfaceDim = Color(0xFFE7D6D8),
    surfaceBright = Paper,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF0F1),
    surfaceContainer = Color(0xFFFCE9EB),
    surfaceContainerHigh = Color(0xFFF6E3E5),
    surfaceContainerHighest = Color(0xFFF1DEE0),
    surfaceTint = Rose
)

private val DarkScheme = darkColorScheme(
    primary = RoseLight,
    onPrimary = Color(0xFF4A2530),
    primaryContainer = Color(0xFF633842),
    onPrimaryContainer = Color(0xFFFFD9DD),
    secondary = Color(0xFFE5BDC1),
    onSecondary = Color(0xFF422A2F),
    secondaryContainer = Color(0xFF5B3F44),
    onSecondaryContainer = Color(0xFFFFD9DE),
    tertiary = Color(0xFFEFBD8E),
    onTertiary = Color(0xFF47290B),
    tertiaryContainer = Color(0xFF65401C),
    onTertiaryContainer = Color(0xFFFFDDB9),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1114),
    onBackground = Color(0xFFF0DEE0),
    surface = Color(0xFF1A1114),
    onSurface = Color(0xFFF0DEE0),
    surfaceVariant = Color(0xFF514447),
    onSurfaceVariant = Color(0xFFD5C2C5),
    outline = Color(0xFF9E8C90),
    outlineVariant = Color(0xFF514447),
    scrim = Color.Black,
    inverseSurface = Color(0xFFF0DEE0),
    inverseOnSurface = Color(0xFF382E30),
    inversePrimary = Rose,
    surfaceDim = Color(0xFF1A1114),
    surfaceBright = Color(0xFF42373A),
    surfaceContainerLowest = Color(0xFF140C0E),
    surfaceContainerLow = Color(0xFF22191B),
    surfaceContainer = Color(0xFF261D1F),
    surfaceContainerHigh = Color(0xFF31282A),
    surfaceContainerHighest = Color(0xFF3C3235),
    surfaceTint = RoseLight
)

private val HolidayLight = lightColorScheme(
    primary = Color(0xFF2F6B4F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9ECDF),
    onPrimaryContainer = Color(0xFF10301F),
    secondary = Color(0xFFD9703A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCC8),
    onSecondaryContainer = Color(0xFF3A1A05),
    tertiary = Color(0xFFB03A48),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD9DC),
    onTertiaryContainer = Color(0xFF40000D),
    background = Color(0xFFFBF5EE),
    onBackground = Color(0xFF20211F),
    surface = Color(0xFFFBF5EE),
    onSurface = Color(0xFF20211F),
    surfaceVariant = Color(0xFFF0E7DA),
    onSurfaceVariant = Color(0xFF544C40),
    outline = Color(0xFF857868),
    outlineVariant = Color(0xFFD8CBBB),
    surfaceDim = Color(0xFFE4D8CA),
    surfaceBright = Color(0xFFFFFBF6),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8EFE4),
    surfaceContainer = Color(0xFFF3EADC),
    surfaceContainerHigh = Color(0xFFEDE3D4),
    surfaceContainerHighest = Color(0xFFE8DECF),
    surfaceTint = Color(0xFF2F6B4F)
)

private val HolidayDark = darkColorScheme(
    primary = Color(0xFF93D6B2),
    onPrimary = Color(0xFF0C2A1B),
    primaryContainer = Color(0xFF1E4632),
    onPrimaryContainer = Color(0xFFD6F2E2),
    secondary = Color(0xFFF0A56B),
    onSecondary = Color(0xFF3A1F0C),
    secondaryContainer = Color(0xFF5A3417),
    onSecondaryContainer = Color(0xFFFFDCC8),
    tertiary = Color(0xFFE58A96),
    onTertiary = Color(0xFF4A0E1B),
    tertiaryContainer = Color(0xFF6B2430),
    onTertiaryContainer = Color(0xFFFFD9DC),
    background = Color(0xFF0E1A20),
    onBackground = Color(0xFFE8F0EC),
    surface = Color(0xFF0E1A20),
    onSurface = Color(0xFFE8F0EC),
    surfaceVariant = Color(0xFF1E3138),
    onSurfaceVariant = Color(0xFFB9C8C6),
    outline = Color(0xFF859694),
    outlineVariant = Color(0xFF35474E),
    surfaceDim = Color(0xFF0E1A20),
    surfaceBright = Color(0xFF2A3B42),
    surfaceContainerLowest = Color(0xFF091418),
    surfaceContainerLow = Color(0xFF14242B),
    surfaceContainer = Color(0xFF182A31),
    surfaceContainerHigh = Color(0xFF22343B),
    surfaceContainerHighest = Color(0xFF2C3E45),
    surfaceTint = Color(0xFF93D6B2)
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 52.sp,
        lineHeight = 56.sp,
        letterSpacing = (-1.4).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-1.1).sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.8).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.3.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.5.sp
    )
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MemoriesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    holiday: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        holiday -> if (darkTheme) HolidayDark else HolidayLight
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkScheme
        else -> LightScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
