package com.gamebooster.data.repository

import com.gamebooster.data.model.GameInfo
import kotlinx.coroutines.flow.Flow

interface GameRepository {

    suspend fun insertGame(game: GameInfo)

    suspend fun insertGames(games: List<GameInfo>)

    suspend fun updateGame(game: GameInfo)

    suspend fun deleteGame(packageName: String)

    fun getAllGames(): Flow<List<GameInfo>>

    suspend fun getGame(packageName: String): GameInfo?

    fun getFavoriteGames(): Flow<List<GameInfo>>

    fun getUserAddedGames(): Flow<List<GameInfo>>

    suspend fun updatePlayTime(packageName: String, timestamp: Long, duration: Long)

    suspend fun setFavorite(packageName: String, isFavorite: Boolean)
}