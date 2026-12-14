package com.gamebooster.data.repository

import com.gamebooster.data.model.QuickApp
import com.gamebooster.data.source.local.QuickAppDao
import com.gamebooster.data.source.local.SettingsDao
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl @Inject constructor(
    private val quickAppDao: QuickAppDao,
    private val settingsDao: SettingsDao
) : SettingsRepository {

    override suspend fun insertQuickApp(app: QuickApp) = quickAppDao.insertQuickApp(app)

    override suspend fun insertQuickApps(apps: List<QuickApp>) = quickAppDao.insertQuickApps(apps)

    override suspend fun updateQuickApp(app: QuickApp) = quickAppDao.updateQuickApp(app)

    override fun getAllQuickApps(): Flow<List<QuickApp>> = quickAppDao.getAllQuickApps()

    override suspend fun getQuickApp(slotIndex: Int): QuickApp? = quickAppDao.getQuickApp(slotIndex)

    override suspend fun clearQuickAppSlot(slotIndex: Int) = quickAppDao.clearQuickAppSlot(slotIndex)

    override suspend fun removeQuickApp(packageName: String) = quickAppDao.removeQuickApp(packageName)

    override suspend fun getEnabledCount(): Int = quickAppDao.getEnabledCount()

    // General Settings
    override suspend fun putString(key: String, value: String) = settingsDao.putString(key, value)

    override suspend fun getString(key: String): String? = settingsDao.getString(key)

    override suspend fun putLong(key: String, value: Long) = settingsDao.putLong(key, value)

    override suspend fun getLong(key: String): Long? = settingsDao.getLong(key)

    override suspend fun putInt(key: String, value: Int) = settingsDao.putInt(key, value)

    override suspend fun getInt(key: String): Int? = settingsDao.getInt(key)

    override suspend fun putBoolean(key: String, value: Boolean) = settingsDao.putBoolean(key, value)

    override suspend fun getBoolean(key: String): Boolean? = settingsDao.getBoolean(key)

    override suspend fun removeSetting(key: String) = settingsDao.removeSetting(key)
}