package com.gamebooster.domain.usecase

import com.gamebooster.data.model.GameInfo
import com.gamebooster.data.repository.GameRepository
import com.gamebooster.domain.model.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetGamesUseCase @Inject constructor(
    private val gameRepository: GameRepository
) {

    operator fun invoke(): Flow<Result<List<GameInfo>>> {
        return gameRepository.getAllGames()
            .map { Result.Success(it) }
            .catch { emit(Result.Error(it)) }
    }

    suspend fun getGame(packageName: String): Result<GameInfo?> {
        return try {
            Result.Success(gameRepository.getGame(packageName))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun addGame(game: GameInfo): Result<Unit> {
        return try {
            gameRepository.insertGame(game)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun removeGame(packageName: String): Result<Unit> {
        return try {
            gameRepository.deleteGame(packageName)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun setFavorite(packageName: String, isFavorite: Boolean): Result<Unit> {
        return try {
            gameRepository.setFavorite(packageName, isFavorite)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}