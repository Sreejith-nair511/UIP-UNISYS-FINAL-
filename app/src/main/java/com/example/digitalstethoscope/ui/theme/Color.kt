package com.example.digitalstethoscope.ui.theme

import androidx.compose.ui.graphics.Color

// ── Primary palette ──────────────────────────────────────────────────────────
val SkyBlue      = Color(0xFF38BDF8)   // primary accent
val SkyBlue20    = Color(0x3338BDF8)
val Emerald      = Color(0xFF34D399)   // online / normal
val Emerald20    = Color(0x3334D399)
val Amber        = Color(0xFFFBBF24)   // warning
val Amber20      = Color(0x33FBBF24)
val Rose         = Color(0xFFEF4444)   // critical
val Rose20       = Color(0x33EF4444)
val Violet       = Color(0xFFA78BFA)   // AI / analytics accent

// ── Backgrounds ──────────────────────────────────────────────────────────────
val BgDeep       = Color(0xFF0B0F1A)   // page background
val BgCard       = Color(0xFF111827)   // card surface
val BgCardAlt    = Color(0xFF1A2235)   // slightly lighter card
val BgInput      = Color(0xFF0D1424)   // input fields
val BorderSubtle = Color(0xFF1E2D45)   // default border
val BorderActive = Color(0xFF2D4A6E)   // focused border

// ── Text ─────────────────────────────────────────────────────────────────────
val TextHigh     = Color(0xFFF1F5F9)   // primary text
val TextMid      = Color(0xFF94A3B8)   // secondary text
val TextLow      = Color(0xFF475569)   // muted / labels

// ── Severity ─────────────────────────────────────────────────────────────────
val SevNormal    = Emerald
val SevPreLeak   = Amber
val SevMinor     = Color(0xFFF97316)   // orange
val SevMajor     = Rose
val SevCritical  = Color(0xFFFF0000)

// ── Legacy aliases (keep for compat) ─────────────────────────────────────────
val CyberBlue        = SkyBlue
val CyberBlue80      = SkyBlue
val NeonGreen        = Emerald
val NeonGreen80      = Emerald
val WarningAmber     = Amber
val CriticalRed      = Rose
val CriticalRed80    = Rose
val EmergencyRed     = SevCritical
val DarkBg           = BgDeep
val DarkSurface      = BgCard
val DarkCard         = BgCard
val DarkCardAlt      = BgCardAlt
val PanelBorder      = BorderSubtle
val TextPrimary      = TextHigh
val TextSecondary    = TextMid
val TextMuted        = TextLow
val SeverityNormal   = SevNormal
val SeverityPreLeak  = SevPreLeak
val SeverityMinor    = SevMinor
val SeverityMajor    = SevMajor
val SeverityCritical = SevCritical
val ChartLine1       = SkyBlue
val ChartLine2       = Emerald
val ChartLine3       = Amber
val ChartLine4       = SevMinor
val Purple80         = Color(0xFFD0BCFF)
val PurpleGrey80     = Color(0xFFCCC2DC)
val Pink80           = Color(0xFFEFB8C8)
val Purple40         = Color(0xFF6650a4)
val PurpleGrey40     = Color(0xFF625b71)
val Pink40           = Color(0xFF7D5260)
