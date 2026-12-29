package hk.uwu.reareye.ui.screen

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private data class RearClockFace(val id: String, val name: String, val detail: String)

private val rearClockFaces = listOf(
    RearClockFace("glass", "Liquid Glass", "Frosted glass · elegant"),
    RearClockFace("orbit", "Orbit", "Concentric rings · futuristic"),
    RearClockFace("classic", "Classic", "Analog · timeless"),
    RearClockFace("editorial", "Editorial", "Bold typography · minimal"),
    RearClockFace("neon", "Neon Pulse", "Accent glow · vivid"),
)

@Composable
fun ClockfacesScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("reareye_clockfaces", Context.MODE_PRIVATE) }
    var selected by remember { mutableStateOf(prefs.getString("selected_face", "glass") ?: "glass") }
    val time = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF090D18), Color(0xFF18243A), Color(0xFF080B13))))
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Zurück", tint = Color.White)
            }
            Column {
                Text("Clock Studio", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Rückdisplay · Zifferblätter", color = Color.White.copy(alpha = .62f), fontSize = 13.sp)
            }
        }

        ClockFacePreview(faceId = selected, time = time, modifier = Modifier.fillMaxWidth().height(220.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Deine Clockfaces", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("${rearClockFaces.size} Designs", color = Color.White.copy(alpha = .55f), fontSize = 12.sp)
        }

        rearClockFaces.forEach { face ->
            val active = selected == face.id
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (active) Color(0xFF9BCBFF).copy(alpha = .16f) else Color.White.copy(alpha = .065f))
                    .border(1.dp, if (active) Color(0xFF9BCBFF).copy(alpha = .65f) else Color.White.copy(alpha = .10f), RoundedCornerShape(20.dp))
                    .clickable {
                        selected = face.id
                        prefs.edit().putString("selected_face", face.id).apply()
                    }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = .10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color(0xFFB8D9FF))
                }
                Column(Modifier.weight(1f).padding(start = 13.dp)) {
                    Text(face.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(face.detail, color = Color.White.copy(alpha = .58f), fontSize = 12.sp)
                }
                if (active) {
                    Icon(Icons.Rounded.Check, contentDescription = "Ausgewählt", tint = Color(0xFFB8D9FF))
                }
            }
        }
        Text(
            "Die Auswahl wird lokal gespeichert. Die Darstellung auf dem Rückdisplay wird im nächsten Integrationsschritt an den REAREye-Clock-Renderer angebunden.",
            color = Color.White.copy(alpha = .48f),
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
    }
}

@Composable
private fun ClockFacePreview(faceId: String, time: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF253B58), Color(0xFF101827), Color(0xFF26334C))))
            .border(1.dp, Color.White.copy(alpha = .24f), RoundedCornerShape(30.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = .035f), radius = size.minDimension * .42f, style = Stroke(width = 1.dp.toPx()))
            drawCircle(Color.White.copy(alpha = .025f), radius = size.minDimension * .31f)
        }
        when (faceId) {
            "classic" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.size(112.dp)) {
                    drawCircle(Color.White.copy(alpha = .10f), style = Stroke(width = 2.dp.toPx()))
                    drawLine(Color.White, center, androidx.compose.ui.geometry.Offset(center.x, center.y - size.height * .32f), 3.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(Color(0xFF9BCBFF), center, androidx.compose.ui.geometry.Offset(center.x + size.width * .28f, center.y + size.height * .08f), 2.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(Color.White, radius = 4.dp.toPx())
                }
                Text(time, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Medium)
            }
            "orbit" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(132.dp)) {
                        drawCircle(Color(0xFF8DCBFF).copy(alpha = .65f), style = Stroke(2.dp.toPx()))
                        drawCircle(Color.White.copy(alpha = .22f), radius = size.minDimension * .34f, style = Stroke(1.dp.toPx()))
                        drawArc(Color(0xFFB8D9FF), -90f, 245f, false, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
                    }
                    Text(time, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Light)
                }
                Text("WEDNESDAY  ·  29", color = Color.White.copy(alpha = .62f), fontSize = 10.sp, letterSpacing = 2.sp)
            }
            "editorial" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(time, color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.ExtraLight, letterSpacing = (-3).sp)
                Text("WEDNESDAY", color = Color(0xFFB8D9FF), fontSize = 11.sp, letterSpacing = 4.sp)
            }
            "neon" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(time, color = Color(0xFF9CF5FF), fontSize = 54.sp, fontWeight = FontWeight.Light, letterSpacing = 1.sp)
                Text("PULSE MODE", color = Color.White.copy(alpha = .62f), fontSize = 10.sp, letterSpacing = 3.sp)
            }
            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(time, color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.ExtraLight, letterSpacing = (-2).sp)
                Box(Modifier.padding(top = 7.dp).clip(CircleShape).background(Color.White.copy(alpha = .13f)).padding(horizontal = 14.dp, vertical = 5.dp)) {
                    Text("WEDNESDAY  ·  29 DEC", color = Color.White.copy(alpha = .82f), fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
            }
        }
    }
}
