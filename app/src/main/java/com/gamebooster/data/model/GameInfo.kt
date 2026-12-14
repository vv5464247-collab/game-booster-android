package com.gamebooster.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameInfo(
    @PrimaryKey
    val packageName: String,
    val label: String,
    val iconUrl: String? = null,
    val isUserAdded: Boolean = false,
    val lastPlayed: Long = 0,
    val totalPlayTime: Long = 0,
    val isFavorite: Boolean = false
) {
    companion object {
        fun createFromPackage(packageName: String, label: String): GameInfo {
            return GameInfo(
                packageName = packageName,
                label = label,
                isUserAdded = false
            )
        }
    }
}