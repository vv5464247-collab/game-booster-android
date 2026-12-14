package com.gamebooster.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quick_apps")
data class QuickApp(
    @PrimaryKey
    val slotIndex: Int, // 0-4 for 5 slots
    val packageName: String,
    val label: String,
    val iconUrl: String? = null,
    val isEnabled: Boolean = true,
    val launchMode: LaunchMode = LaunchMode.FREEFORM
) {
    enum class LaunchMode {
        FREEFORM,     // Freeform/pop-up window
        SPLIT_SCREEN, // Split screen mode
        FULLSCREEN    // Normal fullscreen
    }

    companion object {
        fun createEmpty(slotIndex: Int): QuickApp {
            return QuickApp(
                slotIndex = slotIndex,
                packageName = "",
                label = "Empty Slot ${slotIndex + 1}",
                isEnabled = false
            )
        }
    }
}