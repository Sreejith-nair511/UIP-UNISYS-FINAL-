package com.example.digitalstethoscope.data

import kotlin.math.abs

// ─── Enumerations ────────────────────────────────────────────────────────────

enum class LeakClassification { NORMAL, PRE_LEAK, MINOR_LEAK, MAJOR_LEAK, CRITICAL }
enum class DeviceStatus { ONLINE, OFFLINE, WARNING, CRITICAL, MAINTENANCE }
enum class AlertSeverity { INFO, WARNING, CRITICAL, EMERGENCY }
enum class IncidentStatus { ACTIVE, CONTAINED, RESOLVED, ESCALATED }
enum class ZoneRisk { LOW, MODERATE, HIGH, CRITICAL }

// ─── Core Data Models ─────────────────────────────────────────────────────────

data class SensorDevice(
    val id: String,
    val name: String,
    val zone: String,
    val zoneId: Int,
    val lat: Double,
    val lng: Double,
    val status: DeviceStatus,
    val firmwareVersion: String,
    val batteryLevel: Int,
    val signalStrength: Int,
    val lastSeen: Long,
    val uptimeHours: Int,
    val installDate: Long,
    val pipeDepthM: Double,
    val pipeDiameterMm: Int
)

data class TelemetryRecord(
    val id: Long,
    val deviceId: String,
    val timestamp: Long,
    val pressureBar: Double,
    val temperatureC: Double,
    val acousticDb: Double,
    val vibrationMms: Double,
    val flowRateLpm: Double,
    val aiAnomalyScore: Double,
    val classification: LeakClassification,
    val confidence: Double,
    val fftPeakHz: Double,
    val fftAmplitude: Double
)

data class FftDataset(
    val deviceId: String,
    val timestamp: Long,
    val frequencies: List<Double>,   // Hz bins
    val amplitudes: List<Double>,    // dB values
    val peakFrequency: Double,
    val classification: LeakClassification
)

data class AiPrediction(
    val id: Long,
    val deviceId: String,
    val timestamp: Long,
    val classification: LeakClassification,
    val confidence: Double,
    val anomalyScore: Double,
    val riskLevel: String,
    val predictedLeakVolumeLph: Double?,
    val estimatedTimeToFailureHours: Double?,
    val modelVersion: String,
    val inferenceMs: Int
)

data class Incident(
    val id: String,
    val title: String,
    val zone: String,
    val zoneId: Int,
    val deviceId: String,
    val severity: AlertSeverity,
    val status: IncidentStatus,
    val startTime: Long,
    val resolvedTime: Long?,
    val timeline: List<IncidentEvent>,
    val affectedPipeLength: Double,
    val estimatedLossLiters: Double,
    val technicianId: String?,
    val technicianName: String?
)

data class IncidentEvent(
    val timestamp: Long,
    val description: String,
    val actor: String,
    val eventType: String
)

data class Alert(
    val id: Long,
    val deviceId: String,
    val zone: String,
    val severity: AlertSeverity,
    val title: String,
    val message: String,
    val timestamp: Long,
    val acknowledged: Boolean,
    val aiConfidence: Double
)

data class MqttPacket(
    val id: Long,
    val timestamp: Long,
    val topic: String,
    val payload: String,
    val qos: Int,
    val deviceId: String,
    val direction: String   // "IN" or "OUT"
)

data class SmsRecord(
    val id: Long,
    val timestamp: Long,
    val recipient: String,
    val message: String,
    val type: String,       // "EMERGENCY", "WARNING", "INFO", "BROADCAST"
    val status: String,     // "SENT", "DELIVERED", "FAILED"
    val incidentId: String?
)

data class ZoneSummary(
    val zoneId: Int,
    val zoneName: String,
    val city: String,
    val deviceCount: Int,
    val onlineDevices: Int,
    val activeAlerts: Int,
    val riskLevel: ZoneRisk,
    val avgPressureBar: Double,
    val avgAnomalyScore: Double,
    val lastIncidentTime: Long?,
    val totalIncidents30d: Int,
    val pipeNetworkKm: Double,
    val heatmapIntensity: Float   // 0f–1f for heatmap rendering
)

data class PressureCurvePoint(
    val timestamp: Long,
    val value: Double
)

data class SystemStats(
    val totalDevices: Int,
    val onlineDevices: Int,
    val activeAlerts: Int,
    val criticalAlerts: Int,
    val incidentsToday: Int,
    val resolvedToday: Int,
    val avgSystemHealth: Double,
    val totalLeaksDetected30d: Int,
    val waterSavedLiters: Double,
    val systemUptimePct: Double
)

// ─── Emergency Escalation State ───────────────────────────────────────────────

enum class EscalationLevel { NOMINAL, ANOMALY_DETECTED, LEAK_SUSPECTED, MAJOR_LEAK, CRITICAL_EMERGENCY }

data class EscalationState(
    val level: EscalationLevel = EscalationLevel.NOMINAL,
    val holdDurationMs: Long = 0L,
    val pressureDrop: Double = 0.0,
    val aiConfidence: Double = 0.0,
    val affectedZone: String = "",
    val isActive: Boolean = false,
    val triggerTime: Long = 0L
)
