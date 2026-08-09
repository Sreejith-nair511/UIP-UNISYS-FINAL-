package com.example.digitalstethoscope

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.digitalstethoscope.notification.NotificationHelper
import com.example.digitalstethoscope.ui.screen.MainShell
import com.example.digitalstethoscope.ui.theme.DigitalStethoscopeTheme
import com.example.digitalstethoscope.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    }

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied — handled gracefully in NotificationHelper */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create notification channels
        NotificationHelper.createChannels(this)

        // Request POST_NOTIFICATIONS on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        enableEdgeToEdge()
        setContent {
            DigitalStethoscopeTheme {
                val telemetry      by viewModel.telemetry.collectAsState()
                val devices        by viewModel.devices.collectAsState()
                val alerts         by viewModel.alerts.collectAsState()
                val mqttMessages   by viewModel.mqttMessages.collectAsState()
                val aiInference    by viewModel.aiInference.collectAsState()
                val escalation     by viewModel.escalation.collectAsState()
                val selectedTab    by viewModel.selectedTab.collectAsState()
                val simulationMode by viewModel.simulationMode.collectAsState()
                val isSeeded       by viewModel.isSeeded.collectAsState()

                MainShell(
                    selectedTab      = selectedTab,
                    onTabSelected    = viewModel::selectTab,
                    telemetry        = telemetry,
                    devices          = devices,
                    alerts           = alerts,
                    mqttMessages     = mqttMessages,
                    aiInference      = aiInference,
                    escalation       = escalation,
                    simulationMode   = simulationMode,
                    onToggleSimulation = viewModel::toggleSimulationMode,
                    isLoading        = !isSeeded,
                    modifier         = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                )
            }
        }
    }

    // ── Volume-Down Emergency Trigger ─────────────────────────────────────────
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            event?.startTracking()
            if (event?.repeatCount == 0) viewModel.onEmergencyButtonPressed()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            viewModel.onEmergencyButtonReleased()
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onKeyLongPress(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) return true
        return super.onKeyLongPress(keyCode, event)
    }
}
