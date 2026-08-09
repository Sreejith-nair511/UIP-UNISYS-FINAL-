package com.example.digitalstethoscope.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalstethoscope.data.entity.AlertEntity
import com.example.digitalstethoscope.ui.components.*
import com.example.digitalstethoscope.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AlertsScreen(alerts: List<AlertEntity>) {
    val critical = alerts.count { it.severity == "CRITICAL" }
    val high = alerts.count { it.severity == "HIGH" }
    val unacked = alerts.count { !it.isAcknowledged }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBg).padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item { SectionHeader("ALERT CENTER", "${alerts.size} total alerts in system") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("CRITICAL", "$critical", CriticalRed, Modifier.weight(1f))
                StatCard("HIGH", "$high", SeverityMinor, Modifier.weight(1f))
                StatCard("UNACKED", "$unacked", WarningAmber, Modifier.weight(1f))
                StatCard("TOTAL", "${alerts.size}", CyberBlue, Modifier.weight(1f))
            }
        }
        // Incident timeline for top critical
        item {
            HudPanel(borderColor = CriticalRed.copy(alpha = 0.4f)) {
                Column {
                    SectionHeader("INCIDENT TIMELINE — ZONE 4 PIPE BURST", accent = CriticalRed)
                    Spacer(Modifier.height(8.dp))
                    val events = listOf(
                        Triple("02:14:08", "Emergency escalation initiated — anomaly threshold exceeded", CriticalRed),
                        Triple("02:14:11", "AI confidence exceeded 91% — classification: MAJOR_LEAK", CriticalRed),
                        Triple("02:14:16", "Emergency response protocol activated", CriticalRed),
                        Triple("02:16:03", "MQTT emergency broadcast published to city/emergency/critical", WarningAmber),
                        Triple("02:18:22", "Emergency SMS dispatched to 14 operators", WarningAmber),
                        Triple("02:21:45", "Field team Alpha dispatched — ETA 12 min", CyberBlue),
                        Triple("02:48:17", "Leak isolated — valve closed at junction P-247", NeonGreen),
                        Triple("03:05:33", "Incident resolved — pressure restored to 74.2 bar", NeonGreen),
                    )
                    events.forEach { (time, desc, color) ->
                        Row(Modifier.padding(vertical = 3.dp)) {
                            Text(time, fontSize = 9.sp, color = TextMuted, fontFamily = FontFamily.Monospace,
                                modifier = Modifier.width(60.dp))
                            Box(Modifier.width(2.dp).height(14.dp).background(color).padding(horizontal = 4.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(desc, fontSize = 9.sp, color = color.copy(alpha = 0.9f))
                        }
                    }
                }
            }
        }
        items(alerts.sortedByDescending { it.timestamp }.take(300)) { alert ->
            AlertCard(alert)
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun AlertCard(alert: AlertEntity) {
    val fmt = remember { SimpleDateFormat("MM/dd HH:mm:ss", Locale.getDefault()) }
    val color = severityColor(alert.severity)
    HudPanel(borderColor = color.copy(alpha = if (alert.isAcknowledged) 0.15f else 0.5f)) {
        Row(Modifier.fillMaxWidth()) {
            Box(Modifier.width(3.dp).fillMaxHeight().background(color))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(alert.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                    Spacer(Modifier.weight(1f))
                    SeverityBadge(alert.severity)
                }
                Spacer(Modifier.height(3.dp))
                Text(alert.description, fontSize = 10.sp, color = TextSecondary)
                Spacer(Modifier.height(3.dp))
                Row {
                    Text("Zone: ${alert.zoneId}", fontSize = 9.sp, color = TextMuted)
                    Spacer(Modifier.width(8.dp))
                    Text("Pipe: ${alert.pipeId}", fontSize = 9.sp, color = TextMuted)
                    Spacer(Modifier.weight(1f))
                    Text(fmt.format(Date(alert.timestamp)), fontSize = 9.sp, color = TextMuted,
                        fontFamily = FontFamily.Monospace)
                }
                if (alert.isAcknowledged) {
                    Spacer(Modifier.height(2.dp))
                    Text("✓ ACKNOWLEDGED", fontSize = 8.sp, color = NeonGreen, letterSpacing = 1.sp)
                }
            }
        }
    }
}
