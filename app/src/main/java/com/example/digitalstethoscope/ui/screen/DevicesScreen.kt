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
import com.example.digitalstethoscope.data.entity.DeviceEntity
import com.example.digitalstethoscope.ui.components.*
import com.example.digitalstethoscope.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DevicesScreen(devices: List<DeviceEntity>) {
    val online = devices.count { it.isOnline }
    val critical = devices.count { it.healthStatus == "CRITICAL" }
    val warning = devices.count { it.healthStatus == "WARNING" }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBg).padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            SectionHeader("DEVICE REGISTRY", "${devices.size} ESP32 nodes deployed")
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("ONLINE", "$online", NeonGreen, Modifier.weight(1f))
                StatCard("OFFLINE", "${devices.size - online}", TextMuted, Modifier.weight(1f))
                StatCard("WARNING", "$warning", WarningAmber, Modifier.weight(1f))
                StatCard("CRITICAL", "$critical", CriticalRed, Modifier.weight(1f))
            }
        }
        item {
            // Zone breakdown
            HudPanel {
                Column {
                    SectionHeader("ZONE DISTRIBUTION", accent = CyberBlue)
                    Spacer(Modifier.height(8.dp))
                    val byZone = devices.groupBy { it.zoneId }
                    byZone.entries.take(8).forEach { (zone, devs) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(zone.take(20).padEnd(20), fontSize = 10.sp, color = TextSecondary,
                                fontFamily = FontFamily.Monospace, modifier = Modifier.width(140.dp))
                            Box(Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(3.dp)).background(DarkSurface)) {
                                Box(Modifier.fillMaxHeight()
                                    .fillMaxWidth(devs.size.toFloat() / devices.size.toFloat())
                                    .clip(RoundedCornerShape(3.dp)).background(CyberBlue.copy(alpha = 0.6f)))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("${devs.size}", fontSize = 10.sp, color = CyberBlue,
                                fontFamily = FontFamily.Monospace, modifier = Modifier.width(28.dp))
                        }
                    }
                }
            }
        }
        items(devices.take(200)) { device ->
            DeviceCard(device)
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun DeviceCard(device: DeviceEntity) {
    val fmt = remember { SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()) }
    val statusColor = when (device.healthStatus) {
        "CRITICAL" -> CriticalRed
        "WARNING" -> WarningAmber
        else -> NeonGreen
    }
    HudPanel(borderColor = statusColor.copy(alpha = 0.25f)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OnlineIndicator(device.isOnline)
                    Spacer(Modifier.width(8.dp))
                    Text(device.deviceId, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        color = CyberBlue, fontFamily = FontFamily.Monospace)
                }
                Spacer(Modifier.height(3.dp))
                Text("Zone: ${device.zoneId}  |  Pipe: ${device.pipeId}", fontSize = 9.sp, color = TextSecondary)
                Text("FW: ${device.firmwareVersion}  |  Last: ${fmt.format(Date(device.lastSeen))}", fontSize = 9.sp, color = TextMuted)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                SeverityBadge(device.healthStatus)
                Spacer(Modifier.height(4.dp))
                BatteryBar(device.batteryLevel)
                Spacer(Modifier.height(2.dp))
                SignalBar(device.signalStrength)
            }
        }
    }
}

@Composable
private fun BatteryBar(level: Int) {
    val color = when {
        level < 30 -> CriticalRed
        level < 60 -> WarningAmber
        else -> NeonGreen
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("BAT", fontSize = 8.sp, color = TextMuted, modifier = Modifier.width(24.dp))
        Box(Modifier.width(50.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(DarkSurface)) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(level / 100f).clip(RoundedCornerShape(3.dp)).background(color))
        }
        Spacer(Modifier.width(4.dp))
        Text("$level%", fontSize = 8.sp, color = color, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun SignalBar(rssi: Int) {
    val normalized = ((rssi + 90).toFloat() / 50f).coerceIn(0f, 1f)
    val color = when {
        normalized < 0.3f -> CriticalRed
        normalized < 0.6f -> WarningAmber
        else -> NeonGreen
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("SIG", fontSize = 8.sp, color = TextMuted, modifier = Modifier.width(24.dp))
        Box(Modifier.width(50.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(DarkSurface)) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(normalized).clip(RoundedCornerShape(3.dp)).background(color))
        }
        Spacer(Modifier.width(4.dp))
        Text("${rssi}dBm", fontSize = 8.sp, color = color, fontFamily = FontFamily.Monospace)
    }
}
