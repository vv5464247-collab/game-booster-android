# GameBooster ProGuard Rules

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class com.gamebooster.**Hilt* { *; }

# Keep Room entities and DAOs
-keep class com.gamebooster.data.model.** { *; }
-keep class com.gamebooster.data.source.local.** { *; }

# Keep ViewModels
-keep class com.gamebooster.presentation.**ViewModel { *; }

# Keep Compose related
-keep class androidx.compose.** { *; }
-keep class org.jetbrains.compose.** { *; }

# Keep Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Timber
-keep class timber.log.** { *; }

# Keep Coil
-keep class coil.** { *; }

# Keep GameManager API
-keep class androidx.games.** { *; }

# Keep VPN Service
-keep class com.gamebooster.service.NetworkFirewallVpnService { *; }

# Keep Floating Overlay Service
-keep class com.gamebooster.service.FloatingOverlayService { *; }

# Keep Game Detection Service
-keep class com.gamebooster.service.GameDetectionService { *; }

# Keep System Monitor Service
-keep class com.gamebooster.service.SystemMonitorService { *; }

# Keep Boot Receiver
-keep class com.gamebooster.util.BootReceiver { *; }

# Keep generated Hilt components
-keep class * extends dagger.hilt.android.internal.managers.ViewModelComponentManager { *; }

# Suppress warnings
-dontwarn kotlinx.coroutines.**
-dontwarn dagger.hilt.**
-dontwarn androidx.hilt.**
-dontwarn androidx.compose.**
-dontwarn coil.**
-dontwarn timber.log.**