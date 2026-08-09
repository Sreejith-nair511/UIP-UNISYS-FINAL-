package com.example.digitalstethoscope.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalstethoscope.data.EscalationLevel
import com.example.digitalstethoscope.data.EscalationState
import com.example.digitalstethoscope.data.entity.SensorTelemetryEntity
import com.example.digitalstethoscope.ui.components.*
import com.example.digitalstethoscope.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    telemetry: List<SensorTelemetryEntity>,
    escalation: EscalationState,
    onlineDevices: Int,
    totalDevices: Int,
    activeAlerts: Int
) {
    val isEmergency = escalation.level >= EscalationLevel.MAJOR_LEAK

    val recent        = remember(telemetry) { telemetry.take(200) }
    val avgPressure   = remember(recent) { if (recent.isEmpty()) 0.0 else recent.map { it.pressure }.average() }
    val avgAnomaly    = remember(recent) { if (recent.isEmpty()) 0.0 else recent.map { it.anomalyScore }.average() }
    val criticalCount = remember(recent) { recent.count { it.leakSeverity == "MAJOR_LEAK" } }

    val pressureHistory = remember(telemetry) { telemetry.take(50).map { it.pressure.toFloat() }.reversed() }
    val anomalyHistory  = remember(telemetry) { telemetry.take(50).map { (it.anomalyScore * 100).toFloat() }.reversed() }
    val fftData         = remember { buildFft() }
    val zoneStats       = remember(telemetry) {
        telemetry.groupBy { it.zoneId }
            .map { (z, r) -> Triple(z, r.map { it.anomalyScore }.average(), r.count { it.leakSeverity != "NORMAL" }) }
            .sortedByDescending { it.second }.take(6)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BgDeep),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live header
        item { DashHeader(onlineDevices, totalDevices, isEmergency) }

        // Emergency banner
        if (isEmergency) item { EmergencyBanner(escalation) }

        // 4 KPI cards
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard("Online", "$onlineDevices / $totalDevices", Emerald, Modifier.weight(1f))
                KpiCard("Alerts", "$activeAlerts",
                    if (activeAlerts > 5) Rose else Amber, Modifier.weight(1f))
                KpiCard("Anomaly", "${String.format("%.0f", avgAnomaly * 100)}%",
                    if (avgAnomaly > 0.5) Rose else if (avgAnomaly > 0.2) Amber else Emerald,
                    Modifier.weight(1f))
                KpiCard("Critical", "$criticalCount", Rose, Modifier.weight(1f))
            }
        }

        // Pressure chart
        item {
            DsCard(title = "Pipeline Pressure", subtitle = "${String.format("%.1f", avgPressure)} bar avg",
                accentColor = if (isEmergency) Rose else SkyBlue) {
                Spacer(Modifier.height(8.dp))
                LiveLineChart(
                    data = pressureHistory,
                    color = if (isEmergency) Rose else SkyBlue,
                    modifier = Modifier.fillMaxWidth().height(90.dp)
                )
            }
        }

        // Anomaly + FFT side by side
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DsCard("AI Anomaly", "${String.format("%.0f", avgAnomaly * 100)}%",
                    if (avgAnomaly > 0.4) Amber else Emerald, Modifier.weight(1f)) {
                    Spacer(Modifier.height(6.dp))
                    LiveLineChart(anomalyHistory, Amber, Modifier.fillMaxWidth().height(55.dp))
                }
                DsCard("FFT Spectrum", "0 – 120 Hz", SkyBlue, Modifier.weight(1f)) {
                    Spacer(Modifier.height(6.dp))
                    FftBarChart(
                        data = if (isEmergency) fftData.map { it * (1f + escalation.pressureDrop.toFloat() / 25f) } else fftData,
                        color = if (isEmergency) Rose else SkyBlue,
                        modifier = Modifier.fillMaxWidth().height(55.dp)
                    )
                }
            }
        }

        // Zone risk
        item {
            DsCard("Zone Risk Overview", "${zoneStats.size} zones active") {
                Spacer(Modifier.height(8.dp))
                zoneStats.forEach { (zone, score, events) ->
                    ZoneRow(zone, score, events, isEmergency)
                    Spacer(Modifier.height(5.dp))
                }
            }
        }

        // Live feed — only 8 rows, not 12
        item {
            DsCard("Live Telemetry", "Latest readings") {
                Spacer(Modifier.height(8.dp))
                telemetry.take(8).forEach { rec ->
                    TelemetryRow(rec)
                    Spacer(Modifier.height(3.dp))
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun DashHeader(online: Int, total: Int, emergency: Boolean) {
    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    var time by remember { mutableStateOf(fmt.format(Date())) }
    LaunchedEffect(Unit) { while (true) { kotlinx.coroutines.delay(1000); time = fmt.format(Date()) } }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Command Overview", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextHigh)
            Text("$online of $total nodes online", fontSize = 11.sp, color = TextMid)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(time, fontSize = 13.sp, color = if (emergency) Rose else Emerald,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulsingDot(if (emergency) Rose else Emerald, 5.dp)
                Spacer(Modifier.width(4.dp))
                Text(if (emergency) "EMERGENCY" else "LIVE", fontSize = 9.sp,
                    color = if (emergency) Rose else Emerald, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun EmergencyBanner(escalation: EscalationState) {
    val inf = rememberInfiniteTransition(label = "eb")
    val alpha by inf.animateFloat(0.5f, 1f, infiniteRepeatable(tween(400), RepeatMode.Reverse), label = "a")
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Rose.copy(alpha = 0.1f))
            .border(1.dp, Rose.copy(alpha = alpha), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulsingDot(Rose, 8.dp)
                Spacer(Modifier.width(8.dp))
                Text("CRITICAL INFRASTRUCTURE EMERGENCY", fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, color = Rose, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(4.dp))
            Text("Zone: ${escalation.affectedZone}  ·  Confidence: ${String.format("%.1f", escalation.aiConfidence)}%  ·  Pressure drop: ${String.format("%.1f", escalation.pressureDrop)} bar",
                fontSize = 10.sp, color = Rose.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(label, fontSize = 9.sp, color = TextLow, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
        }
    }
}

@Composable
private fun DsCard(
    title: String,
    subtitle: String = "",
    accentColor: androidx.compose.ui.graphics.Color = SkyBlue,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).height(14.dp)
                .clip(RoundedCornerShape(2.dp)).background(accentColor))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextHigh)
                if (subtitle.isNotEmpty())
                    Text(subtitle, fontSize = 10.sp, color = TextMid)
            }
        }
        content()
    }
}

@Composable
private fun ZoneRow(zone: String, score: Double, events: Int, emergency: Boolean) {
    val color = when {
        score > 0.6 || emergency -> Rose
        score > 0.35 -> SevMinor
        score > 0.15 -> Amber
        else -> Emerald
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(zone.take(16), fontSize = 10.sp, color = TextMid,
            modifier = Modifier.width(110.dp))
        Box(Modifier.weight(1f).height(8.dp)
            .clip(RoundedCornerShape(4.dp)).background(BgDeep)) {
            Box(Modifier.fillMaxHeight()
                .fillMaxWidth(score.toFloat().coerceIn(0.02f, 1f))
                .clip(RoundedCornerShape(4.dp)).background(color.copy(alpha = 0.75f)))
        }
        Spacer(Modifier.width(8.dp))
        Text("${String.format("%.0f", score * 100)}%", fontSize = 10.sp, color = color,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            modifier = Modifier.width(32.dp))
        Text("$events", fontSize = 9.sp, color = TextLow, modifier = Modifier.width(20.dp))
    }
}

@Composable
private fun TelemetryRow(rec: SensorTelemetryEntity) {
    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val color = severityColor(rec.leakSeverity)
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(BgCardAlt)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(fmt.format(Date(rec.timestamp)), fontSize = 9.sp, color = TextLow,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            modifier = Modifier.width(52.dp))
        Spacer(Modifier.width(6.dp))
        Text(rec.pipeId, fontSize = 9.sp, color = SkyBlue,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            modifier = Modifier.width(48.dp))
        Spacer(Modifier.width(6.dp))
        Text("${String.format("%.1f", rec.pressure)} bar", fontSize = 9.sp, color = TextHigh,
            modifier = Modifier.width(52.dp))
        Spacer(Modifier.weight(1f))
        SeverityBadge(rec.leakSeverity)
    }
}

private fun buildFft(): List<Float> {
    val s = mutableListOf<Float>()
    repeat(48) { i ->
        val base = (kotlin.math.sin(i * 0.3) * 60 + 60).toFloat()
        s.add(base + kotlin.random.Random.nextFloat() * 20f)
    }
    return s
}
