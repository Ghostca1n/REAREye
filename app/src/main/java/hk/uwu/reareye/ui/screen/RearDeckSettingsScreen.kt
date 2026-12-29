package hk.uwu.reareye.ui.screen

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext

private data class RearDeckOption(val key: String, val title: String, val subtitle: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val default: Boolean)

@Composable
fun RearDeckSettingsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("reareye_reardeck", Context.MODE_PRIVATE) }
    val options = listOf(
        RearDeckOption("apps", "App-Launcher", "Apps auswählen und über Seiten verteilen", Icons.Rounded.Schedule, true),
        RearDeckOption("music", "Musiksteuerung", "Titel, Interpret, Cover und Wiedergabe", Icons.Rounded.MusicNote, true),
        RearDeckOption("notifications", "Benachrichtigungen", "Kompakte Vorschau auf dem Rückdisplay", Icons.Rounded.Notifications, true),
        RearDeckOption("clock", "Liquid-Glass-Uhr", "Kleine Uhr mit Datum", Icons.Rounded.Schedule, true),
        RearDeckOption("battery_ring", "Akku-Ring", "Akkustand als Ring anzeigen", Icons.Rounded.BatteryFull, true),
        RearDeckOption("ram_ring", "RAM-Ring", "RAM-Auslastung als Ring anzeigen", Icons.Rounded.Memory, false),
    )
    var enabled by remember {
        mutableStateOf(options.associate { it.key to prefs.getBoolean(it.key, it.default) })
    }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF080D18), Color(0xFF1A2A42), Color(0xFF080B13))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Zurück", tint = Color.White,
                modifier = Modifier.size(26.dp))
            Column {
                Text("Rear Deck Studio", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Rückdisplay · Seiten & Widgets", color = Color.White.copy(alpha = .62f), fontSize = 13.sp)
            }
        }
        Text("SEITEN", color = Color(0xFFB8D9FF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        options.forEach { option ->
            val active = enabled[option.key] == true
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = if (active) .105f else .055f))
                    .border(1.dp, if (active) Color(0xFF9BCBFF).copy(alpha = .45f) else Color.White.copy(alpha = .09f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(option.icon, contentDescription = null, tint = Color(0xFFB8D9FF), modifier = Modifier.size(25.dp))
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(option.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(option.subtitle, color = Color.White.copy(alpha = .58f), fontSize = 11.sp, lineHeight = 15.sp)
                }
                Switch(
                    checked = active,
                    onCheckedChange = { value ->
                        enabled = enabled + (option.key to value)
                        prefs.edit().putBoolean(option.key, value).apply()
                    },
                )
            }
        }
        Text(
            "Der REAREye-MAML-Launcher nutzt bereits den nativen App-/Activity-Katalog und ActivityHost. Akku- und RAM-Prozentwerte sind jetzt als Live-Datenquelle verfügbar und werden im Rear-Deck-Theme angezeigt. Musik, Benachrichtigungsseite, Ring-Visualisierung, horizontale Seitennavigation und die Verbindung dieser Schalter mit der Rückdisplay-Konfiguration sind noch in Arbeit.",
            color = Color.White.copy(alpha = .52f), fontSize = 11.sp, lineHeight = 16.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )
    }
}
