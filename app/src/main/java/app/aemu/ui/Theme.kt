/* IDKEmu: the whole look of the client lives here. GPL-3.0; see LICENSE and NOTICE.md.
 * The engine screens only ask for AemuTheme(); the palette, typeface and corner radius come from AppPrefs. */
package app.aemu.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** One of the built-in IDKEmu palettes. [seed] is the color everything is derived from. */
data class IdkPreset(val name: String, val tag: String, val seed: Color)

val IdkPresets = listOf(
    IdkPreset("CARBON", "acid lime on void", Color(0xFFC6FF3D)),
    IdkPreset("NEON", "hot pink circuit", Color(0xFFFF2D8D)),
    IdkPreset("EMBER", "burnt orange", Color(0xFFFF6B1A)),
    IdkPreset("GLACIER", "electric cyan", Color(0xFF22D3EE)),
    IdkPreset("MONO", "cold steel", Color(0xFFD7DEE8)),
)

/** IDKEmu fonts, all from the system so the APK stays light. */
val IdkFonts = listOf("SANS", "TECHNO", "SERIF", "HAND")

fun idkFontFamily(index: Int): FontFamily = when (index) {
    1 -> FontFamily.Monospace
    2 -> FontFamily.Serif
    3 -> FontFamily.Cursive
    else -> FontFamily.SansSerif
}

private fun hsl(h: Float, s: Float, l: Float) =
    Color(androidx.core.graphics.ColorUtils.HSLToColor(floatArrayOf(((h % 360f) + 360f) % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))))

private fun onColor(c: Color) = if (c.luminance() > 0.5f) Color(0xFF0B0D10) else Color.White

/** Builds a full Material 3 scheme from a single seed color picked by the user. */
fun schemeFromSeed(seed: Color, dark: Boolean): androidx.compose.material3.ColorScheme {
    val hsl = FloatArray(3)
    androidx.core.graphics.ColorUtils.colorToHSL(seed.toArgb(), hsl)
    val h = hsl[0]
    val s = hsl[1].coerceIn(0.18f, 1f)
    val ns = (s * 0.22f).coerceAtMost(0.10f) // neutral tint for the near-black surfaces
    return if (!dark) {
        val primary = if (seed.luminance() > 0.72f) hsl(h, s, 0.32f) else seed
        lightColorScheme(
            primary = primary, onPrimary = onColor(primary),
            primaryContainer = hsl(h, s, 0.88f), onPrimaryContainer = hsl(h, s, 0.12f),
            secondary = hsl(h, s * 0.30f, 0.34f), onSecondary = Color.White,
            secondaryContainer = hsl(h, s * 0.45f, 0.90f), onSecondaryContainer = hsl(h, s * 0.4f, 0.12f),
            tertiary = hsl(h + 60f, s * 0.35f, 0.36f), onTertiary = Color.White,
            tertiaryContainer = hsl(h + 60f, s * 0.5f, 0.88f), onTertiaryContainer = hsl(h + 60f, s * 0.4f, 0.12f),
            background = hsl(h, ns * 0.7f, 0.975f), surface = hsl(h, ns * 0.7f, 0.975f),
            surfaceContainerLow = hsl(h, ns * 0.7f, 0.955f), surfaceContainer = hsl(h, ns, 0.935f),
            surfaceContainerHigh = hsl(h, ns, 0.915f), surfaceContainerHighest = hsl(h, ns, 0.89f),
            outline = hsl(h, ns, 0.55f), outlineVariant = hsl(h, ns, 0.82f),
            error = Color(0xFFBA1A1A),
        )
    } else {
        val primary = if (seed.luminance() < 0.42f) hsl(h, s, 0.76f) else seed
        darkColorScheme(
            primary = primary, onPrimary = onColor(primary),
            primaryContainer = hsl(h, s, 0.20f), onPrimaryContainer = hsl(h, s, 0.92f),
            secondary = hsl(h, s * 0.36f, 0.78f), onSecondary = hsl(h, s * 0.3f, 0.12f),
            secondaryContainer = hsl(h, s * 0.30f, 0.20f), onSecondaryContainer = hsl(h, s * 0.45f, 0.90f),
            tertiary = hsl(h + 60f, s * 0.4f, 0.78f), onTertiary = hsl(h + 60f, s * 0.3f, 0.12f),
            tertiaryContainer = hsl(h + 60f, s * 0.3f, 0.20f), onTertiaryContainer = hsl(h + 60f, s * 0.5f, 0.88f),
            background = hsl(h, ns, 0.035f), surface = hsl(h, ns, 0.035f),
            surfaceContainerLowest = hsl(h, ns, 0.025f),
            surfaceContainerLow = hsl(h, ns, 0.055f), surfaceContainer = hsl(h, ns, 0.075f),
            surfaceContainerHigh = hsl(h, ns, 0.105f), surfaceContainerHighest = hsl(h, ns, 0.14f),
            surfaceVariant = hsl(h, ns, 0.14f), onSurfaceVariant = hsl(h, ns * 0.5f, 0.72f),
            outline = hsl(h, ns * 0.5f, 0.36f), outlineVariant = hsl(h, ns, 0.16f),
            error = Color(0xFFFF6B6B),
        )
    }
}

private fun withFamily(base: Typography, f: FontFamily) = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = f),
    displayMedium = base.displayMedium.copy(fontFamily = f),
    displaySmall = base.displaySmall.copy(fontFamily = f),
    headlineLarge = base.headlineLarge.copy(fontFamily = f),
    headlineMedium = base.headlineMedium.copy(fontFamily = f),
    headlineSmall = base.headlineSmall.copy(fontFamily = f),
    titleLarge = base.titleLarge.copy(fontFamily = f),
    titleMedium = base.titleMedium.copy(fontFamily = f),
    titleSmall = base.titleSmall.copy(fontFamily = f),
    bodyLarge = base.bodyLarge.copy(fontFamily = f),
    bodyMedium = base.bodyMedium.copy(fontFamily = f),
    bodySmall = base.bodySmall.copy(fontFamily = f),
    labelLarge = base.labelLarge.copy(fontFamily = f),
    labelMedium = base.labelMedium.copy(fontFamily = f),
    labelSmall = base.labelSmall.copy(fontFamily = f),
)

private fun idkTypography(font: Int): Typography {
    val base = withFamily(Typography(), idkFontFamily(font))
    return base.copy(
        displayLarge = base.displayLarge.copy(fontWeight = FontWeight.Black, letterSpacing = (-2).sp),
        displayMedium = base.displayMedium.copy(fontWeight = FontWeight.Black, letterSpacing = (-1.5).sp),
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp),
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
        labelMedium = base.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
    )
}

private fun idkShapes(radius: Int): Shapes {
    val r = radius.toFloat()
    return Shapes(
        extraSmall = RoundedCornerShape((r * 0.3f).dp),
        small = RoundedCornerShape((r * 0.5f).dp),
        medium = RoundedCornerShape((r * 0.75f).dp),
        large = RoundedCornerShape(r.dp),
        extraLarge = RoundedCornerShape((r * 1.3f).dp),
    )
}

@Composable
fun AemuTheme(forceDark: Boolean? = null, content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    // the main screen stays alive while the mods screen changes the theme: follow the stored values
    val rev = androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.DisposableEffect(ctx) {
        val sp = app.aemu.AppPrefs.prefs(ctx)
        val l = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> rev.intValue++ }
        sp.registerOnSharedPreferenceChangeListener(l)
        onDispose { sp.unregisterOnSharedPreferenceChangeListener(l) }
    }
    rev.intValue
    val dark = forceDark ?: when (app.aemu.AppPrefs.theme(ctx)) {
        app.aemu.AppPrefs.THEME_LIGHT -> false
        app.aemu.AppPrefs.THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }
    val accent = app.aemu.AppPrefs.accentColor(ctx)
    val preset = IdkPresets[app.aemu.AppPrefs.idkPreset(ctx)]
    var scheme = when {
        accent != 0 -> schemeFromSeed(Color(accent), dark)
        Build.VERSION.SDK_INT >= 31 && app.aemu.AppPrefs.dynamicColor(ctx) ->
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        else -> schemeFromSeed(preset.seed, dark)
    }
    if (dark && app.aemu.AppPrefs.idkAmoled(ctx)) {
        scheme = scheme.copy(background = Color.Black, surface = Color.Black,
            surfaceContainerLowest = Color.Black, surfaceContainerLow = Color(0xFF070809))
    }
    MaterialExpressiveTheme(
        colorScheme = scheme,
        motionScheme = MotionScheme.expressive(),
        shapes = idkShapes(app.aemu.AppPrefs.idkRadius(ctx)),
        typography = idkTypography(app.aemu.AppPrefs.idkFont(ctx)),
        content = content,
    )
}

val Mono = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 14.sp)
