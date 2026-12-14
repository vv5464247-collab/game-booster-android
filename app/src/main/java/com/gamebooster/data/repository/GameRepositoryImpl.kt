package com.gamebooster.data.repository

import com.gamebooster.data.model.GameInfo
import com.gamebooster.data.source.local.GameDao
import kotlinx.coroutines.flow.Flow

class GameRepositoryImpl @Inject constructor(
    private val gameDao: GameDao
) : GameRepository {

    override suspend fun insertGame(game: GameInfo) = gameDao.insertGame(game)

    override suspend fun insertGames(games: List<GameInfo>) = gameDao.insertGames(games)

    override suspend fun updateGame(game: GameInfo) = gameDao.updateGame(game)

    override suspend fun deleteGame(packageName: String) = gameDao.deleteGame(packageName)

    override fun getAllGames(): Flow<List<GameInfo>> = gameDao.getAllGames()

    override suspend fun getGame(packageName: String): GameInfo? = gameDao.getGame(packageName)

    override fun getFavoriteGames(): Flow<List<GameInfo>> = gameDao.getFavoriteGames()

    override fun getUserAddedGames(): Flow<List<GameInfo>> = gameDao.getUserAddedGames()

    override suspend fun updatePlayTime(packageName: String, timestamp: Long, duration: Long) =
        gameDao.updatePlayTime(packageName, timestamp, duration)

    override suspend fun setFavorite(packageName: String, isFavorite: Boolean) =
        gameDao.setFavorite(packageName, isFavorite)
}