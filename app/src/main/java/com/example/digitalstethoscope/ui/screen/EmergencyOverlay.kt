package com.example.digitalstethoscope.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalstethoscope.data.EscalationLevel
import com.example.digitalstethoscope.data.EscalationState
import com.example.digitalstethoscope.ui.components.PulsingDot
import com.example.digitalstethoscope.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EmergencyOverlay(escalation: EscalationState) {
    if (!escalation.isActive) return

    val inf = rememberInfiniteTransition(label = "eo")
    val alpha by inf.animateFloat(
        0.05f, 0.25f,
        infiniteRepeatable(tween(400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "oa"
    )
    val borderAlpha by inf.animateFloat(
        0.4f, 1f,
        infiniteRepeatable(tween(300), RepeatMode.Reverse),
        label = "ba"
    )

    val levelColor = when (escalation.level) {
        EscalationLevel.ANOMALY_DETECTED -> WarningAmber
        EscalationLevel.LEAK_SUSPECTED -> SeverityMinor
        EscalationLevel.MAJOR_LEAK -> CriticalRed
        EscalationLevel.CRITICAL_EMERGENCY -> EmergencyRed
        else -> CyberBlue
    }

    val levelText = when (escalation.level) {
        EscalationLevel.ANOMALY_DETECTED -> "ANOMALY ESCALATION DETECTED"
        EscalationLevel.LEAK_SUSPECTED -> "LEAK SUSPECTED — MONITORING"
        EscalationLevel.MAJOR_LEAK -> "MAJOR LEAK ESCALATION"
        EscalationLevel.CRITICAL_EMERGENCY -> "CRITICAL INFRASTRUCTURE EMERGENCY"
        else -> ""
    }

    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val now = remember { fmt.format(Date()) }

    // Full-screen red ambient overlay
    Box(
        Modifier
            .fillMaxSize()
            .background(levelColor.copy(alpha = alpha))
    )

    // Bottom HUD panel
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(DarkBg.copy(alpha = 0.95f), levelColor.copy(alpha = 0.1f))
                    )
                )
                .border(2.dp, levelColor.copy(alpha = borderAlpha), RoundedCornerShape(10.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulsingDot(levelColor, 12.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        levelText,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = levelColor, letterSpacing = 1.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    EscMetric("AI CONFIDENCE", "${String.format("%.1f", escalation.aiConfidence)}%", levelColor)
                    EscMetric("PRESSURE DROP", "${String.format("%.1f", escalation.pressureDrop)} bar", CriticalRed)
                    EscMetric("ZONE", escalation.affectedZone, WarningAmber)
                    EscMetric("HOLD", "${escalation.holdDurationMs / 1000}s", CyberBlue)
                }
                Spacer(Modifier.height(8.dp))
                // Escalation log
                val logs = buildEscalationLog(escalation, now)
                logs.forEach { (time, msg, color) ->
                    Row(Modifier.padding(vertical = 1.dp)) {
                        Text(time, fontSize = 9.sp, color = TextMuted, fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(60.dp))
                        Text("— $msg", fontSize = 9.sp, color = color)
                    }
                }
            }
        }
    }
}

@Composable
private fun EscMetric(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(label, fontSize = 8.sp, color = TextMuted, letterSpacing = 0.5.sp)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color,
            fontFamily = FontFamily.Monospace)
    }
}

private fun buildEscalationLog(
    escalation: EscalationState,
    now: String
): List<Triple<String, String, androidx.compose.ui.graphics.Color>> {
    val held = escalation.holdDurationMs
    val list = mutableListOf<Triple<String, String, androidx.compose.ui.graphics.Color>>()
    list.add(Triple(now, "Emergency escalation initiated", CriticalRed))
    if (held > 500) list.add(Triple(now, "AI anomaly confidence exceeded threshold", WarningAmber))
    if (held > 1000) list.add(Triple(now, "Critical telemetry divergence detected", CriticalRed))
    if (held > 2000) list.add(Triple(now, "Emergency response protocol activated", CriticalRed))
    if (held > 3000) list.add(Triple(now, "MQTT emergency broadcast published", WarningAmber))
    if (held > 4000) list.add(Triple(now, "Infrastructure stabilization sequence started", NeonGreen))
    return list
}
