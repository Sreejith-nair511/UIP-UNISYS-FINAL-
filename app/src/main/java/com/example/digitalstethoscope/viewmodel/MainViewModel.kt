package com.example.digitalstethoscope.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.digitalstethoscope.data.AppRepository
import com.example.digitalstethoscope.data.EscalationLevel
import com.example.digitalstethoscope.data.EscalationState
import com.example.digitalstethoscope.data.entity.*
import com.example.digitalstethoscope.mqtt.MqttManager
import com.example.digitalstethoscope.notification.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val ctx = app.applicationContext

    val telemetry: StateFlow<List<SensorTelemetryEntity>> =
        AppRepository.telemetry.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val devices: StateFlow<List<DeviceEntity>> =
        AppRepository.devices.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val alerts: StateFlow<List<AlertEntity>> =
        AppRepository.alerts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val mqttMessages: StateFlow<List<MQTTMessageEntity>> =
        AppRepository.mqttMessages.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val aiInference: StateFlow<List<AIInferenceEntity>> =
        AppRepository.aiInference.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isSeeded: StateFlow<Boolean> =
        AppRepository.isSeeded.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // ── Escalation ────────────────────────────────────────────────────────────
    private val _escalation = MutableStateFlow(EscalationState())
    val escalation: StateFlow<EscalationState> = _escalation.asStateFlow()

    private var escalationJob: Job? = null
    private var holdStartMs = 0L

    // ── Tab ───────────────────────────────────────────────────────────────────
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()
    fun selectTab(i: Int) { _selectedTab.value = i }

    // ── Simulation mode ───────────────────────────────────────────────────────
    private val _simulationMode = MutableStateFlow(false)
    val simulationMode: StateFlow<Boolean> = _simulationMode.asStateFlow()
    private var simJob: Job? = null

    fun toggleSimulationMode() {
        _simulationMode.value = !_simulationMode.value
        if (_simulationMode.value) startSimulation() else simJob?.cancel()
    }

    private fun startSimulation() {
        simJob = viewModelScope.launch {
            while (_simulationMode.value) {
                delay(Random.nextLong(3000L, 7000L))
                val holdMs = Random.nextLong(1000L, 3500L)
                AppRepository.injectEmergencyTelemetry(holdMs)
                MqttManager.publishEmergency("Simulation Zone", 85.0 + Random.nextDouble(10.0), holdMs / 100.0)
            }
        }
    }

    // ── Emergency escalation (volume-down) ────────────────────────────────────
    fun onEmergencyButtonPressed() {
        holdStartMs = System.currentTimeMillis()
        escalationJob?.cancel()
        escalationJob = viewModelScope.launch {
            while (true) {
                val held = System.currentTimeMillis() - holdStartMs
                val level = when {
                    held < 1000L -> EscalationLevel.ANOMALY_DETECTED
                    held < 2000L -> EscalationLevel.LEAK_SUSPECTED
                    held < 4000L -> EscalationLevel.MAJOR_LEAK
                    else         -> EscalationLevel.CRITICAL_EMERGENCY
                }
                val confidence   = (60.0 + held / 50.0).coerceAtMost(99.0)
                val pressureDrop = (held / 100.0).coerceAtMost(72.0)
                val zone = listOf("Zone 4", "North Grid", "Industrial Sector").random()

                _escalation.value = EscalationState(
                    level = level, holdDurationMs = held,
                    pressureDrop = pressureDrop, aiConfidence = confidence,
                    affectedZone = zone, isActive = true, triggerTime = holdStartMs
                )
                AppRepository.injectEmergencyTelemetry(held)

                // Publish to real MQTT broker
                if (held % 900 < 300) {
                    MqttManager.publishEmergency(zone, confidence, pressureDrop)
                }

                // Send notification at threshold
                if (held == 2000L || (held in 2001L..2300L)) {
                    NotificationHelper.sendEmergencyBroadcast(ctx, zone, confidence)
                }

                delay(300L)
            }
        }
    }

    fun onEmergencyButtonReleased() {
        escalationJob?.cancel()
        NotificationHelper.cancelEmergency(ctx)
        viewModelScope.launch {
            var cur = _escalation.value
            while (cur.aiConfidence > 20.0) {
                delay(500L)
                cur = cur.copy(
                    aiConfidence = (cur.aiConfidence - 5.0).coerceAtLeast(0.0),
                    pressureDrop = (cur.pressureDrop - 3.0).coerceAtLeast(0.0),
                    level = when {
                        cur.aiConfidence > 80 -> EscalationLevel.MAJOR_LEAK
                        cur.aiConfidence > 50 -> EscalationLevel.LEAK_SUSPECTED
                        cur.aiConfidence > 25 -> EscalationLevel.ANOMALY_DETECTED
                        else                  -> EscalationLevel.NOMINAL
                    },
                    isActive = cur.aiConfidence > 25.0
                )
                _escalation.value = cur
            }
            _escalation.value = EscalationState()
        }
    }

    // ── Watch for critical telemetry → push notification ──────────────────────
    private fun watchForCriticalAlerts() {
        viewModelScope.launch {
            telemetry.collect { list ->
                val latest = list.firstOrNull() ?: return@collect
                if (latest.leakSeverity == "MAJOR_LEAK" && latest.aiConfidence > 90.0) {
                    NotificationHelper.sendLeakAlert(
                        ctx, latest.zoneId, latest.leakSeverity, latest.aiConfidence
                    )
                }
            }
        }
    }

    // ── Watch MQTT connection state → notify ──────────────────────────────────
    private fun watchMqttState() {
        viewModelScope.launch {
            MqttManager.connectionState.collect { state ->
                if (state == MqttManager.ConnectionState.CONNECTED ||
                    state == MqttManager.ConnectionState.ERROR) {
                    NotificationHelper.sendMqttStatus(
                        ctx,
                        state == MqttManager.ConnectionState.CONNECTED,
                        MqttManager.HOST
                    )
                }
            }
        }
    }

    init {
        AppRepository.initialize()
        MqttManager.connect()
        watchForCriticalAlerts()
        watchMqttState()
    }

    override fun onCleared() {
        super.onCleared()
        MqttManager.disconnect()
    }
}
