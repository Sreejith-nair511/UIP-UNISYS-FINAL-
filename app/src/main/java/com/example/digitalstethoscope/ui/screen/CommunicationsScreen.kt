package com.example.digitalstethoscope.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalstethoscope.ui.components.*
import com.example.digitalstethoscope.ui.theme.*

@Composable
fun CommunicationsScreen() {
    val smsList = listOf(
        SmsEntry("02:18:22", "+1-555-0142", "EMERGENCY: Major leak detected Zone 4, pipe P-247. Immediate response required. AI confidence: 97.3%", "EMERGENCY", "DELIVERED"),
        SmsEntry("02:18:23", "+1-555-0198", "EMERGENCY: Major leak detected Zone 4, pipe P-247. Immediate response required. AI confidence: 97.3%", "EMERGENCY", "DELIVERED"),
        SmsEntry("02:18:24", "BROADCAST", "CITY ALERT: Infrastructure emergency active in Zone 4. Field teams mobilize immediately.", "BROADCAST", "DELIVERED"),
        SmsEntry("02:21:45", "+1-555-0142", "Field team Alpha dispatched. ETA 12 minutes. Valve isolation kit loaded.", "INFO", "DELIVERED"),
        SmsEntry("02:48:17", "COMMAND", "Leak isolated at junction P-247. Pressure restoring. Incident contained.", "INFO", "DELIVERED"),
        SmsEntry("03:05:33", "BROADCAST", "RESOLVED: Zone 4 incident closed. Normal operations resumed. Report filed.", "INFO", "DELIVERED"),
        SmsEntry("06:44:11", "+1-555-0201", "WARNING: Pressure anomaly detected North Grid P-142. Monitor closely.", "WARNING", "DELIVERED"),
        SmsEntry("09:12:03", "BROADCAST", "Scheduled maintenance reminder: Industrial Sector devices P-280 to P-295 offline 14:00–16:00.", "INFO", "DELIVERED"),
        SmsEntry("11:33:47", "+1-555-0178", "AI ALERT: Pre-leak signature detected Metro Line P-319. Confidence 84.2%. Inspection recommended.", "WARNING", "DELIVERED"),
        SmsEntry("14:02:19", "+1-555-0142", "Maintenance complete. All Industrial Sector devices back online. Firmware updated to v2.7.14.", "INFO", "DELIVERED"),
        SmsEntry("16:55:08", "BROADCAST", "Daily summary: 3 incidents resolved, 247 devices online, system health 94.7%.", "INFO", "DELIVERED"),
        SmsEntry("21:07:44", "+1-555-0198", "CRITICAL: Pressure collapse detected South Reservoir P-401. Emergency protocol initiated.", "EMERGENCY", "DELIVERED"),
        SmsEntry("21:09:12", "BROADCAST", "EMERGENCY ACTIVE: South Reservoir Zone. All available teams respond.", "EMERGENCY", "DELIVERED"),
        SmsEntry("21:44:03", "+1-555-0201", "South Reservoir incident contained. Pipe section isolated. Repair crew en route.", "INFO", "DELIVERED"),
    )

    val chatLog = listOf(
        ChatEntry("02:14:09", "AI ENGINE", "Anomaly detected on P-247. Confidence rising rapidly. Recommend immediate inspection.", false),
        ChatEntry("02:14:22", "OPS-CHEN", "Acknowledged. Dispatching Alpha team now.", true),
        ChatEntry("02:16:03", "AI ENGINE", "Confidence now 97.3%. Classification: MAJOR_LEAK. Pressure drop 42 bar. Escalating.", false),
        ChatEntry("02:18:01", "OPS-CHEN", "Emergency SMS broadcast sent. Alpha team ETA 12 min.", true),
        ChatEntry("02:21:45", "ALPHA-TEAM", "On site. Locating valve junction P-247.", true),
        ChatEntry("02:48:17", "ALPHA-TEAM", "Valve isolated. Leak contained. Pressure stabilizing.", true),
        ChatEntry("03:05:33", "OPS-CHEN", "Incident closed. Filing report. Good work team.", true),
        ChatEntry("06:44:11", "AI ENGINE", "North Grid P-142 showing pre-leak signature. Confidence 74.1%. Monitor recommended.", false),
        ChatEntry("09:12:03", "OPS-MARTINEZ", "Maintenance window starting Industrial Sector. Devices going offline as scheduled.", true),
        ChatEntry("11:33:47", "AI ENGINE", "Metro Line P-319 anomaly score 0.618. Predictive failure window: 14.3 hours.", false),
        ChatEntry("14:02:19", "OPS-MARTINEZ", "Maintenance complete. All devices restored. Firmware v2.7.14 deployed.", true),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBg).padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item { SectionHeader("COMMUNICATIONS CENTER", "Emergency SMS, broadcasts & operator chat") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("SMS SENT", "${smsList.size}", CyberBlue, Modifier.weight(1f))
                StatCard("EMERGENCY", "${smsList.count { it.type == "EMERGENCY" }}", CriticalRed, Modifier.weight(1f))
                StatCard("BROADCAST", "${smsList.count { it.type == "BROADCAST" }}", WarningAmber, Modifier.weight(1f))
            }
        }

        // SMS Log
        item { SectionHeader("EMERGENCY SMS LOG", accent = CriticalRed) }
        item {
            HudPanel {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    smsList.forEach { sms -> SmsCard(sms) }
                }
            }
        }

        // Operator Chat
        item { SectionHeader("OPERATOR COMMUNICATIONS", accent = CyberBlue) }
        item {
            HudPanel {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    chatLog.forEach { chat -> ChatBubble(chat) }
                }
            }
        }

        // AI Summary
        item {
            HudPanel(borderColor = CyberBlue.copy(alpha = 0.4f)) {
                Column {
                    SectionHeader("AI OPERATIONAL SUMMARY", accent = CyberBlue)
                    Spacer(Modifier.height(8.dp))
                    val summaries = listOf(
                        "System processed 5,000+ telemetry records in the last 30 days.",
                        "3 major leak events detected and resolved with zero service disruption.",
                        "Average AI response time: 2.3 seconds from anomaly to alert.",
                        "Predictive maintenance prevented an estimated 4 pipe failures.",
                        "Total water loss prevented: ~142,000 liters.",
                        "System uptime: 99.7% across all 250 deployed nodes.",
                        "Firmware update compliance: 94.4% of devices on latest version.",
                    )
                    summaries.forEach { line ->
                        Row(Modifier.padding(vertical = 2.dp)) {
                            Text("▸", fontSize = 10.sp, color = CyberBlue, modifier = Modifier.width(16.dp))
                            Text(line, fontSize = 10.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

private data class SmsEntry(
    val time: String, val recipient: String, val message: String,
    val type: String, val status: String
)

private data class ChatEntry(
    val time: String, val sender: String, val message: String, val isOperator: Boolean
)

@Composable
private fun SmsCard(sms: SmsEntry) {
    val color = when (sms.type) {
        "EMERGENCY" -> CriticalRed
        "BROADCAST" -> WarningAmber
        "WARNING" -> SeverityPreLeak
        else -> CyberBlue
    }
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.05f))
            .padding(8.dp)
    ) {
        Column(Modifier.width(56.dp)) {
            Text(sms.time, fontSize = 9.sp, color = TextMuted, fontFamily = FontFamily.Monospace)
            Text(sms.type, fontSize = 8.sp, color = color, letterSpacing = 0.5.sp)
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text("→ ${sms.recipient}", fontSize = 9.sp, color = color, fontFamily = FontFamily.Monospace)
            Text(sms.message, fontSize = 9.sp, color = TextSecondary, lineHeight = 13.sp)
        }
        Spacer(Modifier.width(4.dp))
        Text("✓", fontSize = 10.sp, color = NeonGreen)
    }
}

@Composable
private fun ChatBubble(chat: ChatEntry) {
    val align = if (chat.isOperator) Alignment.End else Alignment.Start
    val bgColor = if (chat.isOperator) DarkCard else DarkSurface
    val nameColor = if (chat.isOperator) CyberBlue else NeonGreen

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalAlignment = align
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!chat.isOperator) {
                Text("🤖 ", fontSize = 10.sp)
            }
            Text(chat.sender, fontSize = 9.sp, color = nameColor, fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp)
            Spacer(Modifier.width(6.dp))
            Text(chat.time, fontSize = 8.sp, color = TextMuted, fontFamily = FontFamily.Monospace)
        }
        Spacer(Modifier.height(2.dp))
        Box(
            Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bgColor)
                .border(1.dp, nameColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                .padding(8.dp)
        ) {
            Text(chat.message, fontSize = 10.sp, color = TextPrimary, lineHeight = 14.sp)
        }
    }
}
