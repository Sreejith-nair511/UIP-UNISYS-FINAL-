package com.example.digitalstethoscope.data

import com.example.digitalstethoscope.data.entity.AIInferenceEntity
import com.example.digitalstethoscope.data.entity.AlertEntity
import com.example.digitalstethoscope.data.entity.DeviceEntity
import com.example.digitalstethoscope.data.entity.MQTTMessageEntity
import com.example.digitalstethoscope.data.entity.SensorTelemetryEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

object AppRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _telemetry = MutableStateFlow<List<SensorTelemetryEntity>>(emptyList())
    val telemetry: StateFlow<List<SensorTelemetryEntity>> = _telemetry.asStateFlow()

    private val _devices = MutableStateFlow<List<DeviceEntity>>(emptyList())
    val devices: StateFlow<List<DeviceEntity>> = _devices.asStateFlow()

    private val _alerts = MutableStateFlow<List<AlertEntity>>(emptyList())
    val alerts: StateFlow<List<AlertEntity>> = _alerts.asStateFlow()

    private val _mqttMessages = MutableStateFlow<List<MQTTMessageEntity>>(emptyList())
    val mqttMessages: StateFlow<List<MQTTMessageEntity>> = _mqttMessages.asStateFlow()

    private val _aiInference = MutableStateFlow<List<AIInferenceEntity>>(emptyList())
    val aiInference: StateFlow<List<AIInferenceEntity>> = _aiInference.asStateFlow()

    private val _isSeeded = MutableStateFlow(false)
    val isSeeded: StateFlow<Boolean> = _isSeeded.asStateFlow()

    fun initialize() {
        if (_isSeeded.value) return
        scope.launch {
            val t = SeedData.generateTelemetry()
            val d = SeedData.generateDevices()
            val a = SeedData.generateAlerts()
            val m = SeedData.generateMQTTMessages()
            val ai = SeedData.generateInferenceHistory()
            _telemetry.value = t
            _devices.value = d
            _alerts.value = a
            _mqttMessages.value = m
            _aiInference.value = ai
            _isSeeded.value = true
            startLiveStream()
        }
    }

    private fun startLiveStream() {
        scope.launch {
            while (true) {
                delay(Random.nextLong(1500L, 4000L))
                injectLiveTelemetry()
            }
        }
        scope.launch {
            while (true) {
                delay(Random.nextLong(2000L, 6000L))
                injectLiveMqtt()
            }
        }
    }

    private fun injectLiveTelemetry() {
        val zones = listOf("North Grid", "Central Zone", "Industrial Sector",
            "East Corridor", "South Reservoir", "Metro Line")
        val severity = listOf("NORMAL", "NORMAL", "NORMAL", "PRE_LEAK", "MINOR_LEAK").random()
        val new = SensorTelemetryEntity(
            id = java.util.UUID.randomUUID().toString(),
            pipeId = "P-${100 + Random.nextInt(400)}",
            zoneId = zones.random(),
            pressure = when (severity) {
                "NORMAL" -> Random.nextDouble(65.0, 85.0)
                "PRE_LEAK" -> Random.nextDouble(50.0, 70.0)
                else -> Random.nextDouble(30.0, 55.0)
            },
            temperature = Random.nextDouble(22.0, 52.0),
            humidity = Random.nextDouble(30.0, 90.0),
            vibration = Random.nextDouble(0.5, 8.0),
            acousticLevel = Random.nextDouble(25.0, 90.0),
            fftAmplitude = Random.nextDouble(0.1, 5.0),
            anomalyScore = when (severity) {
                "NORMAL" -> Random.nextDouble(0.02, 0.18)
                "PRE_LEAK" -> Random.nextDouble(0.25, 0.45)
                else -> Random.nextDouble(0.50, 0.78)
            },
            aiConfidence = Random.nextDouble(72.0, 97.0),
            leakSeverity = severity,
            frequency = Random.nextDouble(10.0, 120.0),
            batteryLevel = Random.nextInt(25, 100),
            signalStrength = Random.nextInt(-90, -40),
            timestamp = System.currentTimeMillis()
        )
        val current = _telemetry.value.toMutableList()
        current.add(0, new)
        if (current.size > 5200) current.removeAt(current.lastIndex)
        _telemetry.value = current
    }

    private fun injectLiveMqtt() {
        val severity = listOf("NORMAL", "NORMAL", "WARNING", "CRITICAL").random()
        val new = MQTTMessageEntity(
            id = java.util.UUID.randomUUID().toString(),
            topic = when (severity) {
                "CRITICAL" -> "city/emergency/critical"
                "WARNING" -> "city/alerts/warning"
                else -> "city/telemetry/live"
            },
            payload = """{"device":"ESP32-${1000 + Random.nextInt(200)}","severity":"$severity","pressure":${
                String.format("%.2f", Random.nextDouble(10.0, 90.0))
            },"confidence":${String.format("%.1f", Random.nextDouble(70.0, 99.0))},"ts":${System.currentTimeMillis()}}""",
            qos = Random.nextInt(0, 3),
            retained = false,
            timestamp = System.currentTimeMillis()
        )
        val current = _mqttMessages.value.toMutableList()
        current.add(0, new)
        if (current.size > 4200) current.removeAt(current.lastIndex)
        _mqttMessages.value = current
    }

    fun injectEmergencyTelemetry(holdMs: Long) {
        val current = _telemetry.value.firstOrNull() ?: return
        val spiked = SeedData.generateEmergencySpike(current, holdMs)
        val list = _telemetry.value.toMutableList()
        list.add(0, spiked)
        _telemetry.value = list

        val mqttList = _mqttMessages.value.toMutableList()
        repeat(3) {
            mqttList.add(0, MQTTMessageEntity(
                id = java.util.UUID.randomUUID().toString(),
                topic = "city/emergency/critical",
                payload = """{"severity":"CRITICAL","confidence":${(90 + holdMs / 500).coerceAtMost(99)},"pressure_drop":${String.format("%.1f", holdMs / 100.0)},"status":"EMERGENCY_ACTIVE","ts":${System.currentTimeMillis()}}""",
                qos = 2,
                retained = true,
                timestamp = System.currentTimeMillis()
            ))
        }
        _mqttMessages.value = mqttList
    }
}
