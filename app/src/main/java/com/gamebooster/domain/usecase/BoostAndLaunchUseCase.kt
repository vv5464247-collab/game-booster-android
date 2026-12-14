package com.gamebooster.domain.usecase

import com.gamebooster.data.model.GameInfo
import com.gamebooster.data.repository.GameRepository
import com.gamebooster.data.repository.SystemStatsRepository
import com.gamebooster.domain.model.Result
import javax.inject.Inject

class BoostAndLaunchUseCase @Inject constructor(
    private val gameRepository: GameRepository,
    private val systemStatsRepository: SystemStatsRepository
) {

    operator fun invoke(game: GameInfo): Result<LaunchResult> {
        return try {
            // Step 1: Optimize RAM
            val ramFreed = systemStatsRepository.optimizeRam()

            // Step 2: Request Game Mode (Performance)
            val gameModeSuccess = systemStatsRepository.requestGameMode(
                game.packageName,
                android.content.pm.GameManager.GAME_MODE_PERFORMANCE
            )

            // Step 3: Enable DND
            systemStatsRepository.setDoNotDisturb(true)

            // Step 4: Launch the game
            val launchSuccess = launchGame(game.packageName)

            // Update play time
            gameRepository.updatePlayTime(game.packageName, System.currentTimeMillis(), 0)

            Result.Success(LaunchResult(
                ramFreed = ramFreed,
                gameModeActivated = gameModeSuccess,
                gameLaunched = launchSuccess
            ))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    private fun launchGame(packageName: String): Boolean {
        // This would be called from MainActivity context
        // The actual launch happens in the UI layer
        return true
    }

    data class LaunchResult(
        val ramFreed: Long,
        val gameModeActivated: Boolean,
        val gameLaunched: Boolean
    )
}