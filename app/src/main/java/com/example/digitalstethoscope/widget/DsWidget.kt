package com.example.digitalstethoscope.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.digitalstethoscope.MainActivity
import com.example.digitalstethoscope.data.AppRepository

class DsWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val telemetry = AppRepository.telemetry.value
        val devices   = AppRepository.devices.value
        val alerts    = AppRepository.alerts.value

        val online      = devices.count { it.isOnline }
        val total       = devices.size
        val unacked     = alerts.count { !it.isAcknowledged }
        val avgPressure = if (telemetry.isEmpty()) 0.0 else telemetry.take(20).map { it.pressure }.average()
        val avgAnomaly  = if (telemetry.isEmpty()) 0.0 else telemetry.take(20).map { it.anomalyScore }.average()
        val hasCritical = telemetry.take(20).any { it.leakSeverity == "MAJOR_LEAK" }

        provideContent {
            WidgetContent(
                online = online,
                total = total,
                unacked = unacked,
                avgPressure = avgPressure,
                avgAnomaly = avgAnomaly,
                hasCritical = hasCritical
            )
        }
    }
}

@Composable
private fun WidgetContent(
    online: Int,
    total: Int,
    unacked: Int,
    avgPressure: Double,
    avgAnomaly: Double,
    hasCritical: Boolean
) {
    val bgColor = ColorProvider(Color(0xFF111827))
    val accentColor = if (hasCritical) ColorProvider(Color(0xFFEF4444)) else ColorProvider(Color(0xFF38BDF8))
    val greenColor = ColorProvider(Color(0xFF34D399))
    val textHigh = ColorProvider(Color(0xFFF1F5F9))
    val textMid = ColorProvider(Color(0xFF94A3B8))
    val textLow = ColorProvider(Color(0xFF475569))

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(actionStartActivity<MainActivity>())
            .padding(12.dp),
        contentAlignment = Alignment.TopStart
    ) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Header
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Digital Stethoscope",
                    style = TextStyle(
                        color = accentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    if (hasCritical) "⚠ ALERT" else "● LIVE",
                    style = TextStyle(
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(GlanceModifier.height(8.dp))

            // Stats row
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text("DEVICES", style = TextStyle(color = textLow, fontSize = 8.sp))
                    Text(
                        "$online/$total",
                        style = TextStyle(color = greenColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text("PRESSURE", style = TextStyle(color = textLow, fontSize = 8.sp))
                    Text(
                        "${String.format("%.1f", avgPressure)} bar",
                        style = TextStyle(
                            color = if (avgPressure < 40) ColorProvider(Color(0xFFEF4444)) else accentColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text("ALERTS", style = TextStyle(color = textLow, fontSize = 8.sp))
                    Text(
                        "$unacked",
                        style = TextStyle(
                            color = if (unacked > 0) ColorProvider(Color(0xFFFBBF24)) else greenColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(GlanceModifier.height(6.dp))

            // Anomaly bar
            Text("AI ANOMALY SCORE", style = TextStyle(color = textLow, fontSize = 8.sp))
            Spacer(GlanceModifier.height(2.dp))
            Text(
                "${String.format("%.1f", avgAnomaly * 100)}%  ${
                    when {
                        avgAnomaly > 0.7 -> "CRITICAL"
                        avgAnomaly > 0.4 -> "WARNING"
                        avgAnomaly > 0.2 -> "ELEVATED"
                        else -> "NORMAL"
                    }
                }",
                style = TextStyle(
                    color = when {
                        avgAnomaly > 0.7 -> ColorProvider(Color(0xFFEF4444))
                        avgAnomaly > 0.4 -> ColorProvider(Color(0xFFFBBF24))
                        else -> greenColor
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(GlanceModifier.defaultWeight())

            Text(
                "Tap to open command center",
                style = TextStyle(color = textLow, fontSize = 8.sp)
            )
        }
    }
}

class DsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DsWidget()
}
