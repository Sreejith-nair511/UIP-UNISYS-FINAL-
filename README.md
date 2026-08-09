# Digital Stethoscope - Mobile App

Android companion application for the Digital Stethoscope acoustic AI water conservation system. Built for the 2026 Unisys Innovation Program (UIP), this app provides real-time monitoring, AI-driven leak detection, and emergency alerting for urban water infrastructure.

## Overview

The Digital Stethoscope system uses acoustic sensors deployed across water pipe networks to detect leaks, anomalies, and pressure irregularities. This mobile app connects to those sensors via MQTT, processes AI inference results, and gives field operators and utility managers a live view of the entire pipe network.

## Features

- Real-time sensor telemetry dashboard with pressure, temperature, acoustic, and vibration readings
- AI anomaly scoring and leak classification (Normal, Pre-Leak, Minor Leak, Major Leak, Critical)
- MQTT integration with HiveMQ public broker for live data streaming
- Emergency escalation system triggered by volume-down button hold
- Push notifications for critical leak events and MQTT connection status
- Device management across multiple zones
- AI analytics screen with inference history and confidence scores
- Alerts and incident tracking
- Home screen widget showing live system status
- Simulation mode for testing and demos

## Tech Stack

- Language: Kotlin
- UI: Jetpack Compose with Material 3
- Architecture: MVVM with StateFlow
- Messaging: Eclipse Paho MQTT client
- Notifications: Android NotificationManager with custom channels
- Widget: Jetpack Glance
- Min SDK: 24 (Android 7.0)
- Target SDK: 36

## MQTT Topics

The app subscribes to and publishes on the following topic namespace:

| Topic | Direction | Description |
|---|---|---|
| digitalstethoscope/telemetry/# | Subscribe | Sensor telemetry payloads |
| digitalstethoscope/alerts/# | Subscribe | Alert events |
| digitalstethoscope/emergency/# | Subscribe/Publish | Emergency broadcasts |
| digitalstethoscope/ai/# | Subscribe | AI inference results |
| digitalstethoscope/devices/# | Subscribe | Device status updates |

Default broker: `broker.hivemq.com:1883` (TCP, no auth). TLS on port 8883 is supported.

## Emergency Escalation

Holding the volume-down button triggers a progressive escalation sequence:

- 0-1s: Anomaly Detected
- 1-2s: Leak Suspected
- 2-4s: Major Leak
- 4s+: Critical Emergency

Releasing the button gradually de-escalates the alert state. Emergency events are published to the MQTT broker and trigger push notifications.

## Project Structure

```
Mobile App/
  app/
    src/main/java/com/example/digitalstethoscope/
      data/           - Data models, repository, seed data, Room entities
      mqtt/           - MQTT connection manager
      notification/   - Notification channels and helpers
      ui/
        components/   - Shared Compose components
        screen/       - Dashboard, Devices, Alerts, AI Analytics, MQTT, Emergency screens
        theme/         - Material 3 color, typography, and theme definitions
      viewmodel/      - MainViewModel with coroutine-based state management
      widget/         - Home screen Glance widget
```

## Getting Started

1. Clone the repository
2. Open the `Mobile App` folder in Android Studio
3. Sync Gradle dependencies
4. Connect an Android device or start an emulator (API 24+)
5. Run the app

No API keys or credentials are required. The app connects to the HiveMQ public broker out of the box.

## Permissions

| Permission | Purpose |
|---|---|
| INTERNET | MQTT broker connection |
| ACCESS_NETWORK_STATE | Network availability checks |
| POST_NOTIFICATIONS | Leak and emergency alerts |
| VIBRATE | Alert vibration |
| FOREGROUND_SERVICE | Background MQTT keep-alive |
| WAKE_LOCK | MQTT connection stability |

## Team

2026 Unisys Innovation Program - The Digital Stethoscope
Acoustic AI for Urban Water Conservation
