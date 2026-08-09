package com.example.digitalstethoscope.data.entity

// ─── SensorTelemetryEntity ────────────────────────────────────────────────────
data class SensorTelemetryEntity(
    val id: String,
    val pipeId: String,
    val zoneId: String,
    val pressure: Double,
    val temperature: Double,
    val humidity: Double,
    val vibration: Double,
    val acousticLevel: Double,
    val fftAmplitude: Double,
    val anomalyScore: Double,
    val aiConfidence: Double,
    val leakSeverity: String,   // NORMAL | PRE_LEAK | MINOR_LEAK | MAJOR_LEAK
    val frequency: Double,
    val batteryLevel: Int,
    val signalStrength: Int,
    val timestamp: Long
)

// ─── DeviceEntity ─────────────────────────────────────────────────────────────
data class DeviceEntity(
    val id: String,
    val deviceId: String,
    val pipeId: String,
    val zoneId: String,
    val firmwareVersion: String,
    val batteryLevel: Int,
    val signalStrength: Int,
    val isOnline: Boolean,
    val healthStatus: String,   // HEALTHY | WARNING | CRITICAL
    val lastSeen: Long
)

// ─── AlertEntity ──────────────────────────────────────────────────────────────
data class AlertEntity(
    val id: String,
    val title: String,
    val description: String,
    val severity: String,       // LOW | MEDIUM | HIGH | CRITICAL
    val zoneId: String,
    val pipeId: String,
    val isAcknowledged: Boolean,
    val timestamp: Long
)

// ─── MQTTMessageEntity ────────────────────────────────────────────────────────
data class MQTTMessageEntity(
    val id: String,
    val topic: String,
    val payload: String,
    val qos: Int,
    val retained: Boolean,
    val timestamp: Long
)

// ─── AIInferenceEntity ────────────────────────────────────────────────────────
data class AIInferenceEntity(
    val id: String,
    val pipeId: String,
    val zoneId: String,
    val classification: String, // NORMAL | PRE_LEAK | MINOR_LEAK | MAJOR_LEAK
    val confidence: Double,
    val anomalyScore: Double,
    val frequency: Double,
    val timestamp: Long
)
