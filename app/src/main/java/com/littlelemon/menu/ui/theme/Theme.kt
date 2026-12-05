package com.littlelemon.menu.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.littlelemon.menu.R

val LemonGreen = Color(0xFF495E57)
val LemonYellow = Color(0xFFF4CE14)
val LemonPeach = Color(0xFFEE9972)
val LemonCream = Color(0xFFFBDABB)
val LemonLightGray = Color(0xFFEDEFEE)
val LemonDarkGray = Color(0xFF333333)

val Karla = FontFamily(Font(R.font.karla))
val MarkaziText = FontFamily(Font(R.font.markazi_text))

private val BrandColors = lightColorScheme(
    primary = LemonGreen, onPrimary = Color.White,
    primaryContainer = LemonLightGray, onPrimaryContainer = LemonDarkGray,
    secondary = LemonYellow, onSecondary = LemonDarkGray,
    secondaryContainer = LemonCream, onSecondaryContainer = LemonDarkGray,
    tertiary = LemonPeach, onTertiary = LemonDarkGray,
    background = Color.White, onBackground = LemonDarkGray,
    surface = Color.White, onSurface = LemonDarkGray,
    surfaceVariant = LemonLightGray, onSurfaceVariant = LemonGreen,
    outline = LemonGreen, outlineVariant = LemonLightGray
)
private val BrandTypography = Typography(
    displayLarge = TextStyle(fontFamily = MarkaziText, fontSize = 56.sp, lineHeight = 56.sp),
    headlineLarge = TextStyle(fontFamily = MarkaziText, fontSize = 40.sp, lineHeight = 42.sp),
    headlineMedium = TextStyle(fontFamily = MarkaziText, fontSize = 32.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontFamily = Karla, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Karla, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontFamily = Karla, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Karla, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = Karla, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Karla, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp)
)
/** Fixed brand palette: system dynamic colors cannot override the assessment colors. */
@Composable
fun LittleLemonTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BrandColors, typography = BrandTypography, content = content)
}
