# Nexus Game Booster - Cyberpunk Edition

A modern Android Game Booster & Gaming Overlay application built with Kotlin, Jetpack Compose, and XML Overlay Services featuring a sleek cyberpunk/gaming HUD aesthetic.

## Features

### 🎮 Core Game Booster
- **One-Tap RAM & Cache Cleaner** - Clears background processes and frees memory
- **GameManager API Integration** (Android 12+) - Requests `GAME_MODE_PERFORMANCE` for optimal gaming performance
- **Real-time FPS Counter** - Monitors frame stability during gameplay
- **Thermal Throttling Detection** - Warns when device overheats
- **Gaming Optimizations** - Do Not Disturb, Auto-Brightness Lock, Mistouch Prevention

### 🌐 Network Firewall (VPN-based)
- **Background Data Blocker** - Prevents non-gaming apps from consuming bandwidth
- **Gaming DNS Switcher** - Cloudflare (1.1.1.1), Google (8.8.8.8), Quad9, OpenDNS
- **Live Ping Monitor** - Real-time latency tracking with packet loss alerts

### 🎯 Floating In-Game Overlay (HUD)
- **Draggable Floating Bubble** - Snaps to screen edges, minimal obstruction
- **Quick Panel** - Real-time metrics: FPS, Ping, Battery, CPU Temp, RAM
- **Quick Toggles** - DND, Brightness, VPN, Mistouch Prevention
- **Mini App Dock** - 5 customizable slots for quick app access
- **Freeform Window Launch** - Opens apps in pop-up windows over games
- **Screenshot/Record** - MediaProjection integration

### 🎨 Cyberpunk Design System
- AMOLED Black Background (`#0A0A0F`)
- Neon Cyan (`#00F0FF`) & Electric Purple (`#8A2BE2`) Accents
- Glassmorphism Cards with Glowing Borders
- Animated Circular Gauges
- Haptic Feedback on Interactions

## Architecture

```
MVVM + Hilt DI + Room + Coroutines + Flow + Jetpack Compose
```

### Module Structure
```
app/
├── data/
│   ├── model/          # GameInfo, SystemStats, QuickApp
│   ├── repository/     # Repository implementations
│   └── source/local/   # Room DAOs & Database
├── domain/
│   ├── model/          # Result sealed class
│   └── usecase/        # Business logic use cases
├── presentation/
│   ├── dashboard/      # Main dashboard UI
│   ├── overlay/        # Floating overlay UI
│   ├── settings/       # Settings screen
│   ├── permissions/    # Permission onboarding
│   └── theme/          # Cyberpunk design system
├── service/
│   ├── FloatingOverlayService      # SYSTEM_ALERT_WINDOW HUD
│   ├── NetworkFirewallVpnService   # VPN-based firewall
│   ├── GameDetectionService        # UsageStats game detection
│   └── SystemMonitorService        # Real-time system metrics
└── util/               # Permission, Game, Network utilities
```

## Requirements

- **minSdk**: 31 (Android 12) - Required for GameManager API
- **targetSdk**: 34 (Android 14)
- **Kotlin**: 1.9.22
- **AGP**: 8.4.0

## Permissions Required

| Permission | Purpose |
|------------|---------|
| `SYSTEM_ALERT_WINDOW` | Floating overlay HUD |
| `PACKAGE_USAGE_STATS` | Detect game launch |
| `FOREGROUND_SERVICE` | Background services |
| `ACCESS_NOTIFICATION_POLICY` | Do Not Disturb control |
| `WRITE_SETTINGS` | Brightness lock |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Network monitoring |
| `POST_NOTIFICATIONS` (Android 13+) | Foreground service notifications |

## Building

```bash
# Clone and build
git clone <repo>
cd game-booster
./gradlew assembleDebug

# Or open in Android Studio
```

## Key Implementation Details

### Floating Overlay
- Uses `WindowManager` with `TYPE_APPLICATION_OVERLAY`
- XML layout containers with `ComposeView` for hybrid UI
- Edge-snapping bubble with drag handling
- Foreground service for persistent overlay

### VPN Firewall
- Extends `VpnService` for non-root traffic control
- Packet inspection and per-UID filtering
- DNS interception for gaming DNS switcher
- Background data blocking when game active

### Game Detection
- `UsageStatsManager` for foreground app detection
- Known game package database + keyword matching
- Auto-triggers overlay and optimizations

### System Monitoring
- Foreground service with 1-second polling
- `/proc/stat` for CPU, `/proc/meminfo` for RAM
- Thermal zones for temperature
- BatteryManager for battery info

## Design System

### Colors
```kotlin
Background = #0A0A0F
PrimaryNeon = #00F0FF
SecondaryNeon = #8A2BE2
AccentGreen = #00FF88
AccentRed = #FF2D55
AccentOrange = #FFB800
```

### Typography
- NeonTitle: Bold, wide letter-spacing
- MetricValue: Large bold numbers
- NeonLabel: Small, uppercase, tracked
- ButtonText: Bold, tracked

### Shapes
- CyberCard: 16dp rounded
- CyberButton: 10dp rounded
- OverlayBubble: 28dp rounded

## Freeform Window Support

The app launches quick apps in freeform mode using:
```kotlin
val options = ActivityOptions.makeBasic()
options.setLaunchBounds(Rect(x, y, width, height))
options.setWindowingMode(ActivityOptions.WINDOWING_MODE_FREEFORM)
context.startActivity(intent, options.toBundle())
```

Fallback toast shown if device OEM restricts freeform windows.

## License

MIT License - See LICENSE file for details.

---

Built with ❤️ for the gaming community. **NEXUS BOOSTER** - Unleash peak performance.