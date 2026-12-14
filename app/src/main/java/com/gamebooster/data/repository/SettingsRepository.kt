package com.gamebooster.data.repository

import com.gamebooster.data.model.QuickApp
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    // Quick Apps
    suspend fun insertQuickApp(app: QuickApp)

    suspend fun insertQuickApps(apps: List<QuickApp>)

    suspend fun updateQuickApp(app: QuickApp)

    fun getAllQuickApps(): Flow<List<QuickApp>>

    suspend fun getQuickApp(slotIndex: Int): QuickApp?

    suspend fun clearQuickAppSlot(slotIndex: Int)

    suspend fun removeQuickApp(packageName: String)

    suspend fun getEnabledCount(): Int

    // General Settings
    suspend fun putString(key: String, value: String)

    suspend fun getString(key: String): String?

    suspend fun putLong(key: String, value: Long)

    suspend fun getLong(key: String): Long?

    suspend fun putInt(key: String, value: Int)

    suspend fun getInt(key: String): Int?

    suspend fun putBoolean(key: String, value: Boolean)

    suspend fun getBoolean(key: String): Boolean?

    suspend fun removeSetting(key: String)
}