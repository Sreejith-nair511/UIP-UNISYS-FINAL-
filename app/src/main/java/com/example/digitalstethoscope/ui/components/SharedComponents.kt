package com.example.digitalstethoscope.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalstethoscope.ui.theme.CriticalRed
import com.example.digitalstethoscope.ui.theme.CyberBlue
import com.example.digitalstethoscope.ui.theme.DarkCard
import com.example.digitalstethoscope.ui.theme.DarkSurface
import com.example.digitalstethoscope.ui.theme.NeonGreen
import com.example.digitalstethoscope.ui.theme.PanelBorder
import com.example.digitalstethoscope.ui.theme.SeverityCritical
import com.example.digitalstethoscope.ui.theme.SeverityMajor
import com.example.digitalstethoscope.ui.theme.SeverityMinor
import com.example.digitalstethoscope.ui.theme.SeverityNormal
import com.example.digitalstethoscope.ui.theme.SeverityPreLeak
import com.example.digitalstethoscope.ui.theme.TextMuted
import com.example.digitalstethoscope.ui.theme.TextPrimary
import com.example.digitalstethoscope.ui.theme.TextSecondary
import com.example.digitalstethoscope.ui.theme.WarningAmber

@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = PanelBorder,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DarkCard)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) { content() }
}

@Composable
fun PulsingDot(color: Color, size: Dp = 8.dp) {
    val inf = rememberInfiniteTransition(label = "dot")
    val alpha by inf.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "alpha"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

@Composable
fun SeverityBadge(severity: String) {
    val (color, label) = when (severity.uppercase()) {
        "MAJOR_LEAK" -> SeverityMajor to "MAJOR LEAK"
        "MINOR_LEAK" -> SeverityMinor to "MINOR LEAK"
        "PRE_LEAK" -> SeverityPreLeak to "PRE-LEAK"
        "CRITICAL" -> SeverityCritical to "CRITICAL"
        "HIGH" -> SeverityMajor to "HIGH"
        "MEDIUM" -> WarningAmber to "MEDIUM"
        else -> SeverityNormal to "NORMAL"
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = color,
            letterSpacing = 1.sp)
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color = CyberBlue, modifier: Modifier = Modifier) {
    HudPanel(modifier = modifier, borderColor = color.copy(alpha = 0.3f)) {
        Column {
            Text(label, fontSize = 9.sp, color = TextMuted, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
        }
    }
}

@Composable
fun LiveLineChart(
    data: List<Float>,
    color: Color = CyberBlue,
    modifier: Modifier = Modifier,
    showFill: Boolean = true
) {
    if (data.isEmpty()) return
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val max = data.max().coerceAtLeast(0.001f)
        val min = data.min()
        val range = (max - min).coerceAtLeast(0.001f)
        val pts = data.mapIndexed { i, v ->
            Offset(i / (data.size - 1f) * w, h - ((v - min) / range * h * 0.9f) - h * 0.05f)
        }
        if (showFill && pts.size > 1) {
            val path = Path().apply {
                moveTo(pts.first().x, h)
                pts.forEach { lineTo(it.x, it.y) }
                lineTo(pts.last().x, h)
                close()
            }
            drawPath(path, Brush.verticalGradient(listOf(color.copy(alpha = 0.3f), Color.Transparent)))
        }
        if (pts.size > 1) {
            for (i in 0 until pts.size - 1) {
                drawLine(color, pts[i], pts[i + 1], strokeWidth = 2f, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun FftBarChart(data: List<Float>, color: Color = CyberBlue, modifier: Modifier = Modifier) {
    if (data.isEmpty()) return
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val max = data.max().coerceAtLeast(0.001f)
        val barW = (w / data.size) * 0.7f
        val gap = (w / data.size) * 0.3f
        data.forEachIndexed { i, v ->
            val barH = (v / max) * h * 0.9f
            val x = i * (barW + gap)
            drawRect(
                color = color.copy(alpha = 0.7f),
                topLeft = Offset(x, h - barH),
                size = androidx.compose.ui.geometry.Size(barW, barH)
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String = "", accent: Color = CyberBlue) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).height(16.dp).background(accent))
            Spacer(Modifier.width(8.dp))
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary,
                letterSpacing = 1.5.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
        }
        if (subtitle.isNotEmpty()) {
            Text(subtitle, fontSize = 10.sp, color = TextSecondary, modifier = Modifier.padding(start = 11.dp))
        }
    }
}

@Composable
fun OnlineIndicator(online: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (online) PulsingDot(NeonGreen, 6.dp) else Box(Modifier.size(6.dp).clip(CircleShape).background(TextMuted))
        Spacer(Modifier.width(4.dp))
        Text(if (online) "ONLINE" else "OFFLINE", fontSize = 9.sp,
            color = if (online) NeonGreen else TextMuted, letterSpacing = 1.sp)
    }
}

fun severityColor(s: String): Color = when (s.uppercase()) {
    "MAJOR_LEAK", "CRITICAL" -> SeverityMajor
    "MINOR_LEAK", "HIGH" -> SeverityMinor
    "PRE_LEAK", "MEDIUM" -> SeverityPreLeak
    else -> SeverityNormal
}
