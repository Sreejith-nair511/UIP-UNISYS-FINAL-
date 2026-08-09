package com.example.digitalstethoscope.mqtt

import android.content.Context
import android.util.Log
import com.example.digitalstethoscope.data.entity.MQTTMessageEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttException
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.util.UUID

/**
 * Digital Stethoscope — MQTT Manager
 *
 * Connects to HiveMQ public broker:
 *   Host : broker.hivemq.com
 *   TCP  : 1883   (plain)
 *   WS   : 8000   (WebSocket)
 *   TLS  : 8883   (SSL/TLS)
 *   WSS  : 8884   (TLS WebSocket)
 *
 * This manager uses TCP port 1883 by default (no auth required on public broker).
 * Switch to port 8883 + ssl:// prefix for TLS.
 */
object MqttManager {

    private const val TAG = "DS_MQTT"

    // ── Connection config ────────────────────────────────────────────────────
    const val HOST          = "broker.hivemq.com"
    const val PORT_TCP      = 1883
    const val PORT_WS       = 8000
    const val PORT_TLS      = 8883
    const val PORT_TLS_WS   = 8884

    // Active connection URI — change to "ssl://broker.hivemq.com:8883" for TLS
    private var brokerUri  = "tcp://$HOST:$PORT_TCP"
    private val clientId   = "ds-cmd-${UUID.randomUUID().toString().take(8)}"

    // ── Topics ───────────────────────────────────────────────────────────────
    const val TOPIC_TELEMETRY   = "digitalstethoscope/telemetry/#"
    const val TOPIC_ALERTS      = "digitalstethoscope/alerts/#"
    const val TOPIC_EMERGENCY   = "digitalstethoscope/emergency/#"
    const val TOPIC_AI          = "digitalstethoscope/ai/#"
    const val TOPIC_DEVICES     = "digitalstethoscope/devices/#"
    const val TOPIC_PUBLISH_BASE = "digitalstethoscope"

    // ── State ────────────────────────────────────────────────────────────────
    enum class ConnectionState { DISCONNECTED, CONNECTING, CONNECTED, ERROR }

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _liveMessages = MutableStateFlow<List<MQTTMessageEntity>>(emptyList())
    val liveMessages: StateFlow<List<MQTTMessageEntity>> = _liveMessages.asStateFlow()

    private val _lastError = MutableStateFlow("")
    val lastError: StateFlow<String> = _lastError.asStateFlow()

    private var client: MqttClient? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // ── Connect ──────────────────────────────────────────────────────────────
    fun connect(useTls: Boolean = false) {
        brokerUri = if (useTls) "ssl://$HOST:$PORT_TLS" else "tcp://$HOST:$PORT_TCP"
        scope.launch {
            _connectionState.value = ConnectionState.CONNECTING
            try {
                val persistence = MemoryPersistence()
                client = MqttClient(brokerUri, clientId, persistence)

                val opts = MqttConnectOptions().apply {
                    isCleanSession = true
                    connectionTimeout = 15
                    keepAliveInterval = 30
                    isAutomaticReconnect = true
                    // HiveMQ public broker — no username/password needed
                    // For private broker: userName = "user"; password = "pass".toCharArray()
                }

                client!!.setCallback(object : MqttCallback {
                    override fun connectionLost(cause: Throwable?) {
                        Log.w(TAG, "Connection lost: ${cause?.message}")
                        _connectionState.value = ConnectionState.ERROR
                        _lastError.value = cause?.message ?: "Connection lost"
                        scheduleReconnect()
                    }

                    override fun messageArrived(topic: String, message: MqttMessage) {
                        val payload = String(message.payload)
                        Log.d(TAG, "MSG [$topic] $payload")
                        val entity = MQTTMessageEntity(
                            id = UUID.randomUUID().toString(),
                            topic = topic,
                            payload = payload,
                            qos = message.qos,
                            retained = message.isRetained,
                            timestamp = System.currentTimeMillis()
                        )
                        val current = _liveMessages.value.toMutableList()
                        current.add(0, entity)
                        if (current.size > 500) current.removeAt(current.lastIndex)
                        _liveMessages.value = current
                    }

                    override fun deliveryComplete(token: IMqttDeliveryToken?) {}
                })

                client!!.connect(opts)
                _connectionState.value = ConnectionState.CONNECTED
                _lastError.value = ""
                Log.i(TAG, "Connected to $brokerUri as $clientId")

                // Subscribe to all DS topics
                subscribeAll()

            } catch (e: MqttException) {
                Log.e(TAG, "Connect failed: ${e.message}")
                _connectionState.value = ConnectionState.ERROR
                _lastError.value = "Connect failed: ${e.message}"
                scheduleReconnect()
            }
        }
    }

    private fun subscribeAll() {
        val topics = arrayOf(
            TOPIC_TELEMETRY, TOPIC_ALERTS, TOPIC_EMERGENCY, TOPIC_AI, TOPIC_DEVICES
        )
        val qos = intArrayOf(1, 2, 2, 1, 1)
        try {
            client?.subscribe(topics, qos)
            Log.i(TAG, "Subscribed to ${topics.size} topics")
        } catch (e: MqttException) {
            Log.e(TAG, "Subscribe failed: ${e.message}")
        }
    }

    // ── Publish ──────────────────────────────────────────────────────────────
    fun publish(subtopic: String, payload: String, qos: Int = 1, retained: Boolean = false) {
        scope.launch {
            try {
                if (client?.isConnected == true) {
                    val msg = MqttMessage(payload.toByteArray()).apply {
                        this.qos = qos
                        isRetained = retained
                    }
                    client!!.publish("$TOPIC_PUBLISH_BASE/$subtopic", msg)
                    Log.d(TAG, "Published [$TOPIC_PUBLISH_BASE/$subtopic] $payload")
                }
            } catch (e: MqttException) {
                Log.e(TAG, "Publish failed: ${e.message}")
            }
        }
    }

    fun publishEmergency(zone: String, confidence: Double, pressureDrop: Double) {
        val payload = """{"severity":"CRITICAL","zone":"$zone","confidence":${String.format("%.1f", confidence)},"pressure_drop":${String.format("%.1f", pressureDrop)},"status":"EMERGENCY_ACTIVE","ts":${System.currentTimeMillis()}}"""
        publish("emergency/critical", payload, qos = 2, retained = true)
    }

    fun publishTelemetry(deviceId: String, pressure: Double, anomaly: Double) {
        val payload = """{"device":"$deviceId","pressure":${String.format("%.2f", pressure)},"anomaly":${String.format("%.3f", anomaly)},"ts":${System.currentTimeMillis()}}"""
        publish("telemetry/$deviceId", payload, qos = 1)
    }

    // ── Disconnect ───────────────────────────────────────────────────────────
    fun disconnect() {
        scope.launch {
            try {
                client?.disconnect()
                _connectionState.value = ConnectionState.DISCONNECTED
                Log.i(TAG, "Disconnected")
            } catch (e: MqttException) {
                Log.e(TAG, "Disconnect error: ${e.message}")
            }
        }
    }

    fun isConnected() = client?.isConnected == true

    private fun scheduleReconnect() {
        scope.launch {
            delay(5000L)
            if (_connectionState.value != ConnectionState.CONNECTED) {
                Log.i(TAG, "Attempting reconnect...")
                connect()
            }
        }
    }

    // ── Connection info helper ────────────────────────────────────────────────
    fun connectionInfo(): String = """
        Host    : $HOST
        TCP     : $PORT_TCP   (plain, no auth)
        WS      : $PORT_WS    (WebSocket)
        TLS     : $PORT_TLS   (SSL/TLS)
        TLS-WS  : $PORT_TLS_WS (TLS WebSocket)
        ClientID: $clientId
        Status  : ${_connectionState.value}
    """.trimIndent()
}
