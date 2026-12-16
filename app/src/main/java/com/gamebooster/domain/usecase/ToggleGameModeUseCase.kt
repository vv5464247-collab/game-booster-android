package com.gamebooster.domain.usecase

import com.gamebooster.data.repository.SystemStatsRepository
import com.gamebooster.domain.model.Result
import javax.inject.Inject

class ToggleGameModeUseCase @Inject constructor(
    private val systemStatsRepository: SystemStatsRepository
) {

    suspend suspend operator fun invoke(packageName: String, enable: Boolean): Result<Boolean> {
        return try {
            val mode = if (enable) android.content.pm.SystemStatsRepository.GAME_MODE_PERFORMANCE
            else android.content.pm.SystemStatsRepository.GAME_MODE_STANDARD
            val success = systemStatsRepository.requestGameMode(packageName, mode)
            Result.Success(success)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}