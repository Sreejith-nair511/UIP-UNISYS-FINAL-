package com.example.digitalstethoscope.data

import com.example.digitalstethoscope.data.entity.AIInferenceEntity
import com.example.digitalstethoscope.data.entity.AlertEntity
import com.example.digitalstethoscope.data.entity.DeviceEntity
import com.example.digitalstethoscope.data.entity.MQTTMessageEntity
import com.example.digitalstethoscope.data.entity.SensorTelemetryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import kotlin.math.absoluteValue
import kotlin.random.Random

object SeedData {

    suspend fun generateTelemetry(): List<SensorTelemetryEntity> =
        withContext(Dispatchers.Default) {

            val telemetry = mutableListOf<SensorTelemetryEntity>()

            val zones = listOf(
                "North Grid",
                "Central Zone",
                "Industrial Sector",
                "East Corridor",
                "South Reservoir",
                "Metro Line",
                "Water Sector A",
                "Water Sector B"
            )

            val statuses = listOf(
                "NORMAL",
                "PRE_LEAK",
                "MINOR_LEAK",
                "MAJOR_LEAK"
            )

            val currentTime = System.currentTimeMillis()

            repeat(5000) { index ->

                val zone = zones.random()

                val severity = when {
                    index % 45 == 0 -> "MAJOR_LEAK"
                    index % 18 == 0 -> "MINOR_LEAK"
                    index % 8 == 0 -> "PRE_LEAK"
                    else -> "NORMAL"
                }

                val pressure = when (severity) {
                    "NORMAL" -> Random.nextDouble(65.0, 85.0)
                    "PRE_LEAK" -> Random.nextDouble(50.0, 70.0)
                    "MINOR_LEAK" -> Random.nextDouble(30.0, 55.0)
                    else -> Random.nextDouble(5.0, 25.0)
                }

                val anomaly = when (severity) {
                    "NORMAL" -> Random.nextDouble(0.02, 0.18)
                    "PRE_LEAK" -> Random.nextDouble(0.25, 0.45)
                    "MINOR_LEAK" -> Random.nextDouble(0.50, 0.78)
                    else -> Random.nextDouble(0.85, 0.99)
                }

                val fftAmplitude = when (severity) {
                    "NORMAL" -> Random.nextDouble(0.1, 0.8)
                    "PRE_LEAK" -> Random.nextDouble(1.0, 3.0)
                    "MINOR_LEAK" -> Random.nextDouble(3.5, 7.0)
                    else -> Random.nextDouble(8.0, 15.0)
                }

                val confidence = when (severity) {
                    "NORMAL" -> Random.nextDouble(70.0, 88.0)
                    "PRE_LEAK" -> Random.nextDouble(82.0, 92.0)
                    "MINOR_LEAK" -> Random.nextDouble(90.0, 97.0)
                    else -> Random.nextDouble(97.0, 99.9)
                }

                telemetry.add(
                    SensorTelemetryEntity(
                        id = UUID.randomUUID().toString(),
                        pipeId = "P-${100 + Random.nextInt(400)}",
                        zoneId = zone,
                        pressure = pressure,
                        temperature = Random.nextDouble(22.0, 52.0),
                        humidity = Random.nextDouble(30.0, 90.0),
                        vibration = Random.nextDouble(0.5, 15.0),
                        acousticLevel = Random.nextDouble(25.0, 110.0),
                        fftAmplitude = fftAmplitude,
                        anomalyScore = anomaly,
                        aiConfidence = confidence,
                        leakSeverity = severity,
                        frequency = Random.nextDouble(10.0, 120.0),
                        batteryLevel = Random.nextInt(25, 100),
                        signalStrength = Random.nextInt(-90, -40),
                        timestamp = currentTime - Random.nextLong(1000L, 2592000000L)
                    )
                )
            }

            telemetry
        }

    suspend fun generateDevices(): List<DeviceEntity> =
        withContext(Dispatchers.Default) {

            val devices = mutableListOf<DeviceEntity>()

            repeat(250) { index ->

                devices.add(
                    DeviceEntity(
                        id = UUID.randomUUID().toString(),
                        deviceId = "ESP32-${1000 + index}",
                        pipeId = "P-${100 + index}",
                        zoneId = listOf(
                            "North Grid",
                            "Industrial Sector",
                            "Metro Line",
                            "South Reservoir"
                        ).random(),
                        firmwareVersion = "v2.${Random.nextInt(1, 9)}.${Random.nextInt(0, 20)}",
                        batteryLevel = Random.nextInt(30, 100),
                        signalStrength = Random.nextInt(-90, -35),
                        isOnline = Random.nextBoolean(),
                        healthStatus = listOf(
                            "HEALTHY",
                            "WARNING",
                            "CRITICAL"
                        ).random(),
                        lastSeen = System.currentTimeMillis() -
                                Random.nextLong(1000L, 86400000L)
                    )
                )
            }

            devices
        }

    suspend fun generateAlerts(): List<AlertEntity> =
        withContext(Dispatchers.Default) {

            val alerts = mutableListOf<AlertEntity>()

            repeat(1200) { index ->

                val severity = when {
                    index % 20 == 0 -> "CRITICAL"
                    index % 8 == 0 -> "HIGH"
                    index % 4 == 0 -> "MEDIUM"
                    else -> "LOW"
                }

                alerts.add(
                    AlertEntity(
                        id = UUID.randomUUID().toString(),
                        title = when (severity) {
                            "CRITICAL" -> "Critical Infrastructure Failure"
                            "HIGH" -> "Major Leak Escalation"
                            "MEDIUM" -> "Pressure Instability"
                            else -> "Acoustic Variance Detected"
                        },
                        description = when (severity) {
                            "CRITICAL" ->
                                "Emergency response required immediately."
                            "HIGH" ->
                                "Rapid anomaly escalation detected."
                            "MEDIUM" ->
                                "Pressure values drifting beyond threshold."
                            else ->
                                "Minor acoustic fluctuations observed."
                        },
                        severity = severity,
                        zoneId = listOf(
                            "North Grid",
                            "Industrial Sector",
                            "Central Zone",
                            "Metro Line"
                        ).random(),
                        pipeId = "P-${100 + Random.nextInt(300)}",
                        isAcknowledged = Random.nextBoolean(),
                        timestamp = System.currentTimeMillis() -
                                Random.nextLong(1000L, 1209600000L)
                    )
                )
            }

            alerts
        }

    suspend fun generateMQTTMessages(): List<MQTTMessageEntity> =
        withContext(Dispatchers.Default) {

            val mqttMessages = mutableListOf<MQTTMessageEntity>()

            repeat(4000) { index ->

                val severity = listOf(
                    "NORMAL",
                    "WARNING",
                    "CRITICAL"
                ).random()

                mqttMessages.add(
                    MQTTMessageEntity(
                        id = UUID.randomUUID().toString(),
                        topic = when (severity) {
                            "CRITICAL" ->
                                "city/emergency/critical"
                            "WARNING" ->
                                "city/alerts/warning"
                            else ->
                                "city/telemetry/live"
                        },
                        payload =
                        """
                        {
                            "device":"ESP32-${1000 + Random.nextInt(200)}",
                            "severity":"$severity",
                            "pressure":${Random.nextDouble(10.0, 90.0)},
                            "confidence":${Random.nextDouble(70.0, 99.0)},
                            "zone":"Zone-${Random.nextInt(1, 8)}",
                            "status":"ACTIVE"
                        }
                        """.trimIndent(),
                        qos = Random.nextInt(0, 2),
                        retained = Random.nextBoolean(),
                        timestamp = System.currentTimeMillis() -
                                Random.nextLong(1000L, 604800000L)
                    )
                )
            }

            mqttMessages
        }

    suspend fun generateInferenceHistory(): List<AIInferenceEntity> =
        withContext(Dispatchers.Default) {

            val inference = mutableListOf<AIInferenceEntity>()

            repeat(3500) { index ->

                val classification = when {
                    index % 30 == 0 -> "MAJOR_LEAK"
                    index % 12 == 0 -> "MINOR_LEAK"
                    index % 5 == 0 -> "PRE_LEAK"
                    else -> "NORMAL"
                }

                inference.add(
                    AIInferenceEntity(
                        id = UUID.randomUUID().toString(),
                        pipeId = "P-${100 + Random.nextInt(350)}",
                        zoneId = "Zone-${Random.nextInt(1, 10)}",
                        classification = classification,
                        confidence = when (classification) {
                            "NORMAL" ->
                                Random.nextDouble(72.0, 88.0)

                            "PRE_LEAK" ->
                                Random.nextDouble(82.0, 93.0)

                            "MINOR_LEAK" ->
                                Random.nextDouble(91.0, 97.0)

                            else ->
                                Random.nextDouble(97.0, 99.9)
                        },
                        anomalyScore = when (classification) {
                            "NORMAL" ->
                                Random.nextDouble(0.01, 0.18)

                            "PRE_LEAK" ->
                                Random.nextDouble(0.22, 0.45)

                            "MINOR_LEAK" ->
                                Random.nextDouble(0.50, 0.80)

                            else ->
                                Random.nextDouble(0.90, 0.99)
                        },
                        frequency = Random.nextDouble(12.0, 120.0),
                        timestamp = System.currentTimeMillis() -
                                Random.nextLong(1000L, 2592000000L)
                    )
                )
            }

            inference
        }

    fun generateEmergencySpike(
        current: SensorTelemetryEntity,
        holdDuration: Long
    ): SensorTelemetryEntity {

        val multiplier = (holdDuration / 1000.0)
            .coerceAtLeast(1.0)
            .coerceAtMost(5.0)

        val escalation = multiplier * 18.0

        return current.copy(
            pressure = (current.pressure - escalation)
                .coerceAtLeast(3.0),

            acousticLevel = current.acousticLevel +
                    escalation * 4,

            fftAmplitude = current.fftAmplitude +
                    escalation * 2,

            anomalyScore = (
                    current.anomalyScore +
                            multiplier * 0.22
                    ).coerceAtMost(0.99),

            aiConfidence = (
                    current.aiConfidence +
                            multiplier * 4.0
                    ).coerceAtMost(99.9),

            vibration = current.vibration +
                    escalation,

            frequency = current.frequency +
                    escalation * 2.0,

            leakSeverity = when {
                multiplier < 2.0 -> "PRE_LEAK"
                multiplier < 4.0 -> "MINOR_LEAK"
                else -> "MAJOR_LEAK"
            },

            timestamp = System.currentTimeMillis()
        )
    }

    fun operationalLog(): List<String> {

        val formatter = SimpleDateFormat(
            "HH:mm:ss",
            Locale.getDefault()
        )

        return listOf(
            "${formatter.format(System.currentTimeMillis())} - Emergency escalation initiated",
            "${formatter.format(System.currentTimeMillis())} - AI confidence exceeded threshold",
            "${formatter.format(System.currentTimeMillis())} - Pressure instability detected",
            "${formatter.format(System.currentTimeMillis())} - MQTT emergency broadcast active",
            "${formatter.format(System.currentTimeMillis())} - Infrastructure response protocol engaged"
        )
    }

    fun waveformData(): List<Float> {

        val values = mutableListOf<Float>()

        repeat(256) { index ->

            val base = kotlin.math.sin(index * 0.12).toFloat() * 40f
            val noise = Random.nextFloat() * 15f

            values.add(
                (base + noise).absoluteValue
            )
        }

        return values
    }

    fun fftSpectrum(): List<Float> {

        val spectrum = mutableListOf<Float>()

        repeat(128) {

            spectrum.add(
                Random.nextFloat() * 120f
            )
        }

        return spectrum
    }
}