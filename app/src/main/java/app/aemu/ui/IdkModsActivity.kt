/* IDKEmu mods: palette, accent, typeface, corners, dark surfaces. GPL-3.0; see LICENSE and NOTICE.md. */
package app.aemu.ui

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aemu.AppPrefs
import app.aemu.BuildConfig

class IdkModsActivity : ComponentActivity() {
    override fun attachBaseContext(base: Context) = super.attachBaseContext(AppPrefs.wrap(base))
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { AemuTheme { IdkModsScreen(onBack = ::finish, onRestyle = ::recreate) } }
    }
}

private val IdkAccents = listOf(
    0xFFC6FF3D, 0xFFFF2D8D, 0xFFFF6B1A, 0xFF22D3EE, 0xFF8B5CF6,
    0xFF34D399, 0xFFF43F5E, 0xFFFFD60A, 0xFFE879F9, 0xFF94A3B8,
).map { it.toInt() }

@Composable
private fun IdkModsScreen(onBack: () -> Unit, onRestyle: () -> Unit) {
    val ctx = LocalContext.current
    var preset by remember { mutableIntStateOf(AppPrefs.idkPreset(ctx)) }
    var accent by remember { mutableIntStateOf(AppPrefs.accentColor(ctx)) }
    var mode by remember { mutableIntStateOf(AppPrefs.theme(ctx)) }
    var font by remember { mutableIntStateOf(AppPrefs.idkFont(ctx)) }
    var radius by remember { mutableIntStateOf(AppPrefs.idkRadius(ctx)) }
    var amoled by remember { mutableStateOf(AppPrefs.idkAmoled(ctx)) }
    var dynamic by remember { mutableStateOf(AppPrefs.dynamicColor(ctx)) }
    var picker by remember { mutableStateOf(false) }

    val palette = IdkPresets[preset]
    val custom = if (accent == 0) palette.seed else Color(accent)

    if (picker) {
        ColorPickerDialog(
            initial = custom,
            onDismiss = { picker = false },
            onReset = {
                accent = 0; AppPrefs.setAccentColor(ctx, 0); picker = false
            },
            onApply = { c ->
                accent = c.toArgb() or 0xFF000000.toInt()
                AppPrefs.setAccentColor(ctx, accent)
                picker = false
            },
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding()
            .navigationBarsPadding().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
            }
            Column(Modifier.weight(1f).padding(start = 4.dp)) {
                Text("IDK // MODS", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("стиль клиента", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
        }

        // live preview of the current combination
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(AppPrefs.idkRadius(ctx).dp))
                .background(Brush.linearGradient(listOf(custom.copy(alpha = 0.95f), custom.copy(alpha = 0.25f),
                    MaterialTheme.colorScheme.surfaceContainerHigh)))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(AppPrefs.idkRadius(ctx).dp))
                .padding(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("IDK", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onPrimary)
                    Text("EMU", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.55f))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onPrimary))
                }
                Text("твой андроид в кармане", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.width(64.dp).height(26.dp).clip(RoundedCornerShape(13.dp))
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)))
                    Box(Modifier.width(96.dp).height(26.dp).clip(RoundedCornerShape(13.dp))
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f)))
                    Box(Modifier.width(40.dp).height(26.dp).clip(RoundedCornerShape(13.dp))
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.28f)))
                }
            }
        }

        IdkSection("ПАЛИТРА", "цвет всей оболочки") {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IdkPresets.forEachIndexed { i, p ->
                    val on = accent == 0 && preset == i
                    Column(
                        Modifier.width(112.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (on) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer)
                            .border(if (on) 2.dp else 1.dp,
                                if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(18.dp))
                            .clickable { preset = i; accent = 0; AppPrefs.setIdkPreset(ctx, i); AppPrefs.setAccentColor(ctx, 0) }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(Modifier.fillMaxWidth().height(38.dp).clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(p.seed, p.seed.copy(alpha = 0.25f)))))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(p.name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            if (on) Icon(Icons.Rounded.Check, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                        Text(p.tag, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }

        IdkSection("АКЦЕНТ", "свой цвет вместо палитры") {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IdkAccents.forEach { c ->
                    val on = accent != 0 && accent == c
                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color(c))
                        .border(if (on) 3.dp else 1.dp,
                            if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .clickable { accent = c; AppPrefs.setAccentColor(ctx, c) })
                }
                Box(Modifier.size(36.dp).clip(CircleShape)
                    .background(Brush.sweepGradient(listOf(Color(0xFFFF0055), Color(0xFFFFD60A), Color(0xFF22D3EE),
                        Color(0xFF8B5CF6), Color(0xFFFF0055))))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable { picker = true })
            }
        }

        IdkSection("РЕЖИМ", "светлая или тёмная оболочка") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("СИСТЕМА" to 0, "СВЕТЛАЯ" to 1, "ТЁМНАЯ" to 2).forEach { (name, value) ->
                    FilterChip(selected = mode == value, onClick = {
                        mode = value; AppPrefs.setTheme(ctx, value); onRestyle()
                    }, label = { Text(name) })
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("AMOLED-чёрный", style = MaterialTheme.typography.titleSmall)
                    Text("чистый чёрный фон в тёмной теме", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = amoled, onCheckedChange = { amoled = it; AppPrefs.setIdkAmoled(ctx, it) })
            }
            if (Build.VERSION.SDK_INT >= 31) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Цвета обоев", style = MaterialTheme.typography.titleSmall)
                        Text("Material You вместо палитры IDK", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = dynamic, onCheckedChange = {
                        dynamic = it; AppPrefs.setDynamicColor(ctx, it)
                    })
                }
            }
        }

        IdkSection("ШРИФТ", "системные начертания, без загрузки файлов") {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IdkFonts.forEachIndexed { i, name ->
                    FilterChip(selected = font == i, onClick = {
                        font = i; AppPrefs.setIdkFont(ctx, i)
                    }, label = { Text(name) })
                }
            }
            Text("IDKEmu — твой андроид в кармане", modifier = Modifier.padding(top = 10.dp),
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = idkFontFamily(font)))
        }

        IdkSection("УГЛЫ", "радиус карточек и кнопок: ${radius}dp") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CropSquare, null, tint = MaterialTheme.colorScheme.primary)
                Slider(value = radius.toFloat(), onValueChange = {
                    radius = it.toInt(); AppPrefs.setIdkRadius(ctx, radius)
                }, valueRange = 4f..32f, steps = 27, modifier = Modifier.weight(1f).padding(start = 12.dp))
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = {
                preset = 0; accent = 0; font = 0; radius = 22; amoled = true; mode = 0
                AppPrefs.setIdkPreset(ctx, 0); AppPrefs.setAccentColor(ctx, 0)
                AppPrefs.setIdkFont(ctx, 0); AppPrefs.setIdkRadius(ctx, 22)
                AppPrefs.setIdkAmoled(ctx, true); AppPrefs.setTheme(ctx, 0)
                onRestyle()
            }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.RestartAlt, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("СБРОС")
            }
            Button(onClick = onBack, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors()) {
                Text("ГОТОВО")
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun IdkSection(title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(4.dp, 16.dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.primary))
            Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp))
            Spacer(Modifier.weight(1f))
            Text(subtitle, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Card(shape = RoundedCornerShape(AppPrefs.idkRadius(LocalContext.current).dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
        }
    }
}
