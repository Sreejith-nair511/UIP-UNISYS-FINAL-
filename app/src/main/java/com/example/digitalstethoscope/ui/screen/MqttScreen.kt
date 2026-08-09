package com.example.digitalstethoscope.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.digitalstethoscope.data.entity.MQTTMessageEntity
import com.example.digitalstethoscope.mqtt.MqttManager
import com.example.digitalstethoscope.ui.components.*
import com.example.digitalstethoscope.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MqttScreen(messages: List<MQTTMessageEntity>) {
    val mqttState by MqttManager.connectionState.collectAsState()
    val liveMessages by MqttManager.liveMessages.collectAsState()
    val lastError by MqttManager.lastError.collectAsState()

    // Merge seeded + live messages, live first
    val allMessages = remember(liveMessages, messages) {
        (liveMessages + messages).take(300)
    }

    val emergency = allMessages.count { it.topic.contains("emergency") }
    val warning   = allMessages.count { it.topic.contains("warning") || it.topic.contains("alert") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BgDeep),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Connection panel
        item {
            ConnectionPanel(mqttState, lastError)
        }

        // Broker info
        item {
            BrokerInfoPanel()
        }

        // Stats
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("Total", "${allMessages.size}", SkyBlue, Modifier.weight(1f))
                StatPill("Emergency", "$emergency", Rose, Modifier.weight(1f))
                StatPill("Warning", "$warning", Amber, Modifier.weight(1f))
                StatPill("Live", "${liveMessages.size}", Emerald, Modifier.weight(1f))
            }
        }

        // Message stream header
        item {
            Text("Message Stream", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextHigh)
        }

        items(allMessages) { msg ->
            MqttPacketRow(msg, isLive = liveMessages.contains(msg))
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun ConnectionPanel(state: MqttManager.ConnectionState, error: String) {
    val (statusColor, statusText) = when (state) {
        MqttManager.ConnectionState.CONNECTED    -> Emerald to "Connected"
        MqttManager.ConnectionState.CONNECTING   -> Amber to "Connecting..."
        MqttManager.ConnectionState.ERROR        -> Rose to "Error"
        MqttManager.ConnectionState.DISCONNECTED -> TextLow to "Disconnected"
    }

    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .border(1.dp, statusColor.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (state == MqttManager.ConnectionState.CONNECTED)
                PulsingDot(statusColor, 8.dp)
            else
                androidx.compose.foundation.layout.Box(
                    Modifier.size(8.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(statusColor)
                )
            Spacer(Modifier.width(8.dp))
            Text(statusText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = statusColor)
            Spacer(Modifier.weight(1f))
            // Connect / Disconnect button
            if (state == MqttManager.ConnectionState.DISCONNECTED || state == MqttManager.ConnectionState.ERROR) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SkyBlue.copy(alpha = 0.15f))
                        .border(1.dp, SkyBlue.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .clickable { MqttManager.connect() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Connect", fontSize = 10.sp, color = SkyBlue, fontWeight = FontWeight.Bold)
                }
            } else if (state == MqttManager.ConnectionState.CONNECTED) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Rose.copy(alpha = 0.1f))
                        .border(1.dp, Rose.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .clickable { MqttManager.disconnect() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Disconnect", fontSize = 10.sp, color = Rose)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        InfoRow("Broker", MqttManager.HOST)
        InfoRow("Active port", "${MqttManager.PORT_TCP} (TCP)")
        InfoRow("Topics", "digitalstethoscope/#")
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text("Error: $error", fontSize = 9.sp, color = Rose)
        }
    }
}

@Composable
private fun BrokerInfoPanel() {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            .padding(14.dp)
    ) {
        Text("HiveMQ Public Broker", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextHigh)
        Spacer(Modifier.height(8.dp))
        InfoRow("Host",          MqttManager.HOST)
        InfoRow("TCP (plain)",   "${MqttManager.PORT_TCP}   — no auth required")
        InfoRow("WebSocket",     "${MqttManager.PORT_WS}   — ws://broker.hivemq.com:8000/mqtt")
        InfoRow("TLS/SSL",       "${MqttManager.PORT_TLS}  — ssl://broker.hivemq.com:8883")
        InfoRow("TLS WebSocket", "${MqttManager.PORT_TLS_WS} — wss://broker.hivemq.com:8884/mqtt")
        Spacer(Modifier.height(6.dp))
        Text(
            "Public broker — no username/password needed. " +
            "Switch to TLS port 8883 for encrypted transport.",
            fontSize = 9.sp, color = TextLow, lineHeight = 13.sp
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, fontSize = 10.sp, color = TextLow, modifier = Modifier.width(100.dp))
        Text(value, fontSize = 10.sp, color = TextMid,
            fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun StatPill(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BgCard)
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color,
            fontFamily = FontFamily.Monospace)
        Text(label, fontSize = 8.sp, color = TextLow)
    }
}

@Composable
private fun MqttPacketRow(msg: MQTTMessageEntity, isLive: Boolean) {
    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val topicColor = when {
        msg.topic.contains("emergency") -> Rose
        msg.topic.contains("warning") || msg.topic.contains("alert") -> Amber
        msg.topic.contains("ai") -> Violet
        else -> SkyBlue
    }
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(BgCard)
            .border(1.dp, topicColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // QoS badge
            Box(
                Modifier.clip(RoundedCornerShape(4.dp))
                    .background(topicColor.copy(alpha = 0.12f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text("Q${msg.qos}", fontSize = 8.sp, color = topicColor, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(6.dp))
            Text(msg.topic, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = topicColor,
                fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
            if (isLive) {
                Text("LIVE", fontSize = 8.sp, color = Emerald, letterSpacing = 0.5.sp)
                Spacer(Modifier.width(6.dp))
            }
            Text(fmt.format(Date(msg.timestamp)), fontSize = 9.sp, color = TextLow,
                fontFamily = FontFamily.Monospace)
        }
        Spacer(Modifier.height(5.dp))
        Text(
            msg.payload.take(160),
            fontSize = 9.sp, color = Emerald.copy(alpha = 0.85f),
            fontFamily = FontFamily.Monospace, lineHeight = 13.sp
        )
    }
}
