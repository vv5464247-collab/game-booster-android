package com.gamebooster.domain.usecase

import com.gamebooster.data.model.QuickApp
import com.gamebooster.data.repository.SettingsRepository
import com.gamebooster.domain.model.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ManageQuickAppsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {

    fun getAllQuickApps(): Flow<Result<List<QuickApp>>> {
        return settingsRepository.getAllQuickApps()
            .map { Result.Success(it) }
            .catch { emit(Result.Error(it)) }
    }

    suspend fun setQuickApp(slotIndex: Int, packageName: String, label: String, iconUrl: String? = null): Result<Unit> {
        return try {
            val app = QuickApp(
                slotIndex = slotIndex,
                packageName = packageName,
                label = label,
                iconUrl = iconUrl,
                isEnabled = packageName.isNotBlank()
            )
            settingsRepository.insertQuickApp(app)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun clearQuickAppSlot(slotIndex: Int): Result<Unit> {
        return try {
            settingsRepository.clearQuickAppSlot(slotIndex)
            // Insert empty placeholder
            val emptyApp = QuickApp.createEmpty(slotIndex)
            settingsRepository.insertQuickApp(emptyApp)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun removeQuickApp(packageName: String): Result<Unit> {
        return try {
            settingsRepository.removeQuickApp(packageName)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getEnabledCount(): Result<Int> {
        return try {
            Result.Success(settingsRepository.getEnabledCount())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // Settings
    suspend fun putBoolean(key: String, value: Boolean): Result<Unit> {
        return try {
            settingsRepository.putBoolean(key, value)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getBoolean(key: String, default: Boolean = false): Result<Boolean> {
        return try {
            Result.Success(settingsRepository.getBoolean(key) ?: default)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun putString(key: String, value: String): Result<Unit> {
        return try {
            settingsRepository.putString(key, value)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getString(key: String): Result<String?> {
        return try {
            Result.Success(settingsRepository.getString(key))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}