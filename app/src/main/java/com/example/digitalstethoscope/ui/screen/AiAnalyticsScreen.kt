package com.example.digitalstethoscope.ui.screen

import androidx.compose.foundation.background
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
import com.example.digitalstethoscope.data.entity.AIInferenceEntity
import com.example.digitalstethoscope.data.entity.SensorTelemetryEntity
import com.example.digitalstethoscope.ui.components.*
import com.example.digitalstethoscope.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AiAnalyticsScreen(
    inference: List<AIInferenceEntity>,
    telemetry: List<SensorTelemetryEntity>
) {
    val normal = inference.count { it.classification == "NORMAL" }
    val preLeak = inference.count { it.classification == "PRE_LEAK" }
    val minor = inference.count { it.classification == "MINOR_LEAK" }
    val major = inference.count { it.classification == "MAJOR_LEAK" }
    val avgConf = if (inference.isEmpty()) 0.0 else inference.map { it.confidence }.average()

    val confidenceHistory = remember(inference) {
        inference.take(80).map { it.confidence.toFloat() }.reversed()
    }
    val anomalyTrend = remember(inference) {
        inference.take(80).map { (it.anomalyScore * 100).toFloat() }.reversed()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBg).padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item { SectionHeader("AI INFERENCE ENGINE", "Model v3.7.2 — ${inference.size} predictions logged") }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("AVG CONF", "${String.format("%.1f", avgConf)}%", CyberBlue, Modifier.weight(1f))
                StatCard("NORMAL", "$normal", NeonGreen, Modifier.weight(1f))
                StatCard("PRE-LEAK", "$preLeak", WarningAmber, Modifier.weight(1f))
                StatCard("LEAKS", "${minor + major}", CriticalRed, Modifier.weight(1f))
            }
        }

        // Classification distribution
        item {
            HudPanel {
                Column {
                    SectionHeader("CLASSIFICATION DISTRIBUTION", accent = CyberBlue)
                    Spacer(Modifier.height(10.dp))
                    val total = inference.size.toFloat().coerceAtLeast(1f)
                    ClassBar("NORMAL", normal, total, NeonGreen)
                    Spacer(Modifier.height(6.dp))
                    ClassBar("PRE-LEAK", preLeak, total, WarningAmber)
                    Spacer(Modifier.height(6.dp))
                    ClassBar("MINOR LEAK", minor, total, SeverityMinor)
                    Spacer(Modifier.height(6.dp))
                    ClassBar("MAJOR LEAK", major, total, CriticalRed)
                }
            }
        }

        // Confidence trend
        item {
            HudPanel {
                Column {
                    SectionHeader("AI CONFIDENCE TREND", "Last 80 inference cycles")
                    Spacer(Modifier.height(8.dp))
                    LiveLineChart(confidenceHistory, CyberBlue, Modifier.fillMaxWidth().height(90.dp))
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Older", fontSize = 9.sp, color = TextMuted)
                        Text("Latest", fontSize = 9.sp, color = TextMuted)
                    }
                }
            }
        }

        // Anomaly score trend
        item {
            HudPanel {
                Column {
                    SectionHeader("ANOMALY SCORE TREND", "Risk escalation over time")
                    Spacer(Modifier.height(8.dp))
                    LiveLineChart(anomalyTrend, WarningAmber, Modifier.fillMaxWidth().height(90.dp))
                }
            }
        }

        // Risk forecast
        item {
            HudPanel(borderColor = WarningAmber.copy(alpha = 0.3f)) {
                Column {
                    SectionHeader("PREDICTIVE RISK FORECAST", accent = WarningAmber)
                    Spacer(Modifier.height(8.dp))
                    val forecasts = listOf(
                        Triple("North Grid — P-142", "87.3%", "4.2 hrs"),
                        Triple("Industrial Sector — P-287", "74.1%", "8.7 hrs"),
                        Triple("Metro Line — P-319", "61.8%", "14.3 hrs"),
                        Triple("East Corridor — P-098", "43.2%", "22.1 hrs"),
                        Triple("South Reservoir — P-401", "28.9%", "38.6 hrs"),
                    )
                    forecasts.forEach { (pipe, risk, eta) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(pipe, fontSize = 10.sp, color = TextSecondary,
                                modifier = Modifier.weight(1f))
                            Text(risk, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                color = if (risk.dropLast(1).toFloat() > 70) CriticalRed else WarningAmber,
                                fontFamily = FontFamily.Monospace, modifier = Modifier.width(50.dp))
                            Text("ETA: $eta", fontSize = 9.sp, color = TextMuted,
                                fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // Recent inference log
        item { SectionHeader("INFERENCE LOG", "Recent AI predictions") }
        items(inference.sortedByDescending { it.timestamp }.take(100)) { inf ->
            InferenceRow(inf)
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun ClassBar(label: String, count: Int, total: Float, color: androidx.compose.ui.graphics.Color) {
    val pct = count / total
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label.padEnd(12), fontSize = 10.sp, color = TextSecondary,
            fontFamily = FontFamily.Monospace, modifier = Modifier.width(90.dp))
        Box(Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(3.dp)).background(DarkSurface)) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(pct.coerceIn(0.01f, 1f))
                .clip(RoundedCornerShape(3.dp)).background(color.copy(alpha = 0.7f)))
        }
        Spacer(Modifier.width(8.dp))
        Text("$count", fontSize = 10.sp, color = color, fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(40.dp))
        Text("${String.format("%.1f", pct * 100)}%", fontSize = 9.sp, color = TextMuted,
            fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun InferenceRow(inf: AIInferenceEntity) {
    val fmt = remember { SimpleDateFormat("MM/dd HH:mm:ss", Locale.getDefault()) }
    val color = severityColor(inf.classification)
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.04f))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(fmt.format(Date(inf.timestamp)), fontSize = 9.sp, color = TextMuted,
            fontFamily = FontFamily.Monospace, modifier = Modifier.width(90.dp))
        Text(inf.pipeId, fontSize = 9.sp, color = CyberBlue, fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(52.dp))
        Text("${String.format("%.1f", inf.confidence)}%", fontSize = 9.sp, color = color,
            fontFamily = FontFamily.Monospace, modifier = Modifier.width(48.dp))
        Text("Score: ${String.format("%.3f", inf.anomalyScore)}", fontSize = 9.sp, color = TextMuted,
            fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
        SeverityBadge(inf.classification)
    }
}
