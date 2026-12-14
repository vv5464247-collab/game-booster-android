package com.gamebooster.domain.usecase

import com.gamebooster.data.repository.SystemStatsRepository
import com.gamebooster.domain.model.Result
import javax.inject.Inject

class OptimizeRamUseCase @Inject constructor(
    private val systemStatsRepository: SystemStatsRepository
) {

    operator fun invoke(): Result<Long> {
        return try {
            val freed = systemStatsRepository.optimizeRam()
            Result.Success(freed)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}