/* IDKEmu home chrome: brand header, hero, catalog banner. GPL-3.0; see LICENSE and NOTICE.md. */
package app.aemu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aemu.BuildConfig

/** Brand row plus the two cards that make the IDKEmu home look nothing like the stock AEmulator library. */
@Composable
fun IdkHomeHeader(
    imageCount: Int,
    activeCount: Int,
    onCatalog: () -> Unit,
    onMods: () -> Unit,
    onSettings: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(c.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text("IDK", color = c.onPrimary, fontWeight = FontWeight.Black, fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace, letterSpacing = (-0.5).sp)
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("IDK", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp)
                    Text("EMU", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp, color = c.primary)
                }
                Text("FIRMWARE LAB · v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace, color = c.onSurfaceVariant)
            }
            IconButton(onClick = onCatalog) { Icon(Icons.Rounded.List, "Каталог прошивок", tint = c.primary) }
            IconButton(onClick = onMods) { Icon(Icons.Rounded.Tune, "IDK Mods", tint = c.primary) }
            IconButton(onClick = onSettings) { Icon(Icons.Rounded.Settings, "Настройки") }
        }

        Spacer(Modifier.height(14.dp))

        // hero: big statement, live counters
        Box(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
                .background(Brush.linearGradient(listOf(c.surfaceContainerHigh, c.surfaceContainerLow)))
                .border(1.dp, c.primary.copy(alpha = 0.35f), MaterialTheme.shapes.extraLarge)
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("IDK//CLIENT", style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace, color = c.primary)
                    Spacer(Modifier.height(4.dp))
                    Text("ТВОЙ\nАНДРОИД.", style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black, lineHeight = 36.sp)
                    Text("В КАРМАНЕ.", style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black, lineHeight = 36.sp, color = c.primary)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IdkStat("$imageCount", "ОБРАЗОВ")
                        IdkStat(if (activeCount > 0) "$activeCount" else "0", "В СЕТИ")
                    }
                }
                Box(
                    Modifier.size(74.dp).clip(CircleShape).background(c.primary.copy(alpha = 0.12f))
                        .border(1.dp, c.primary.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Android, null, Modifier.size(40.dp), tint = c.primary)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // catalog banner: the whole firmware library is one tap from the home screen
        Row(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(c.primary)
                .clickable(onClick = onCatalog).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(c.onPrimary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.List, null, Modifier.size(22.dp), tint = c.onPrimary)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text("КАТАЛОГ ПРОШИВОК", style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black, color = c.onPrimary)
                Text("HTC Sense, TouchWiz, MIUI, AOSP и другие", style = MaterialTheme.typography.bodySmall,
                    color = c.onPrimary.copy(alpha = 0.75f))
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = c.onPrimary)
        }

        Spacer(Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("МОИ СИСТЕМЫ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Text("$imageCount", style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace, color = c.primary)
        }
    }
}

@Composable
private fun IdkStat(value: String, label: String) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.clip(RoundedCornerShape(10.dp)).background(c.surfaceContainerHighest.copy(alpha = 0.6f))
        .padding(horizontal = 10.dp, vertical = 6.dp)) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace, color = c.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant, maxLines = 1)
    }
}
