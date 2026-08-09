package com.example.digitalstethoscope.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalstethoscope.data.EscalationState
import com.example.digitalstethoscope.data.entity.*
import com.example.digitalstethoscope.mqtt.MqttManager
import com.example.digitalstethoscope.ui.components.PulsingDot
import com.example.digitalstethoscope.ui.theme.*

@Composable
fun MainShell(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    telemetry: List<SensorTelemetryEntity>,
    devices: List<DeviceEntity>,
    alerts: List<AlertEntity>,
    mqttMessages: List<MQTTMessageEntity>,
    aiInference: List<AIInferenceEntity>,
    escalation: EscalationState,
    simulationMode: Boolean,
    onToggleSimulation: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val mqttState by MqttManager.connectionState.collectAsState()
    val unacked = alerts.count { !it.isAcknowledged }

    Box(modifier.background(BgDeep)) {
        Column(Modifier.fillMaxSize()) {
            TopBar(simulationMode, onToggleSimulation, mqttState)
            NavBar(selectedTab, onTabSelected, unacked)
            Box(Modifier.weight(1f)) {
                if (isLoading) {
                    LoadingScreen()
                } else {
                    when (selectedTab) {
                        0 -> DashboardScreen(telemetry, escalation,
                            devices.count { it.isOnline }, devices.size, unacked)
                        1 -> DevicesScreen(devices)
                        2 -> AlertsScreen(alerts)
                        3 -> MqttScreen(mqttMessages)
                        4 -> AiAnalyticsScreen(aiInference, telemetry)
                        5 -> CommunicationsScreen()
                    }
                }
                EmergencyOverlay(escalation)
            }
        }
    }
}

@Composable
private fun TopBar(
    simulationMode: Boolean,
    onToggleSimulation: () -> Unit,
    mqttState: MqttManager.ConnectionState
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(BgCard)
            .bottomDivider()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App name + subtitle
        Column(Modifier.weight(1f)) {
            Text(
                "Digital Stethoscope",
                fontSize = 15.sp, fontWeight = FontWeight.Bold,
                color = SkyBlue, letterSpacing = 0.5.sp
            )
            Text(
                "Water Infrastructure Monitor",
                fontSize = 10.sp, color = TextLow
            )
        }

        // MQTT status pill
        MqttPill(mqttState)

        Spacer(Modifier.width(8.dp))

        // Simulation toggle
        SimToggle(simulationMode, onToggleSimulation)
    }
}

@Composable
private fun MqttPill(state: MqttManager.ConnectionState) {
    val (color, label) = when (state) {
        MqttManager.ConnectionState.CONNECTED    -> Emerald to "MQTT"
        MqttManager.ConnectionState.CONNECTING   -> Amber to "SYNC"
        MqttManager.ConnectionState.ERROR        -> Rose to "ERR"
        MqttManager.ConnectionState.DISCONNECTED -> TextLow to "OFF"
    }
    Row(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (state == MqttManager.ConnectionState.CONNECTED)
            PulsingDot(color, 5.dp)
        else
            Box(Modifier.size(5.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 9.sp, color = color, fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp)
    }
}

@Composable
private fun SimToggle(active: Boolean, onToggle: () -> Unit) {
    val color = if (active) Amber else TextLow
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = if (active) 0.12f else 0.06f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .clickable { onToggle() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            if (active) "● SIM ON" else "○ SIM",
            fontSize = 9.sp, color = color, fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun NavBar(selected: Int, onSelect: (Int) -> Unit, unacked: Int) {
    val items = listOf(
        "Dashboard" to "⬡",
        "Devices"   to "◈",
        "Alerts"    to "⚠",
        "MQTT"      to "⇄",
        "AI"        to "◉",
        "Comms"     to "✉"
    )
    Row(
        Modifier
            .fillMaxWidth()
            .background(BgCard)
            .bottomDivider()
    ) {
        items.forEachIndexed { i, (label, icon) ->
            val active = i == selected
            val color  = if (active) SkyBlue else TextLow
            Box(
                Modifier
                    .weight(1f)
                    .clickable { onSelect(i) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        Text(icon, fontSize = 13.sp, color = color)
                        if (i == 2 && unacked > 0) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 5.dp, y = (-3).dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Rose)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(label, fontSize = 8.sp, color = color, letterSpacing = 0.3.sp)
                    if (active) {
                        Spacer(Modifier.height(3.dp))
                        Box(Modifier.width(16.dp).height(2.dp)
                            .clip(RoundedCornerShape(1.dp)).background(SkyBlue))
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    val inf = rememberInfiniteTransition(label = "load")
    val pulse by inf.animateFloat(
        0.4f, 1f,
        infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "p"
    )
    Box(Modifier.fillMaxSize().background(BgDeep), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Digital Stethoscope", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = SkyBlue.copy(alpha = pulse))
            Spacer(Modifier.height(6.dp))
            Text("Water Infrastructure Monitor", fontSize = 11.sp, color = TextLow)
            Spacer(Modifier.height(28.dp))
            Text("Initialising sensor network...", fontSize = 11.sp, color = Emerald)
            Spacer(Modifier.height(4.dp))
            Text("Loading 5,000+ historical records", fontSize = 10.sp, color = TextLow)
        }
    }
}

private fun Modifier.bottomDivider(): Modifier = this.drawBehind {
    drawLine(
        color = BorderSubtle,
        start = androidx.compose.ui.geometry.Offset(0f, size.height),
        end   = androidx.compose.ui.geometry.Offset(size.width, size.height),
        strokeWidth = 1.dp.toPx()
    )
}
