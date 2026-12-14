package com.gamebooster.data.source.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gamebooster.data.model.GameInfo
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameInfo)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameInfo>)

    @Update
    suspend fun updateGame(game: GameInfo)

    @Query("DELETE FROM games WHERE packageName = :packageName")
    suspend fun deleteGame(packageName: String)

    @Query("SELECT * FROM games ORDER BY isFavorite DESC, lastPlayed DESC")
    fun getAllGames(): Flow<List<GameInfo>>

    @Query("SELECT * FROM games WHERE packageName = :packageName")
    suspend fun getGame(packageName: String): GameInfo?

    @Query("SELECT * FROM games WHERE isFavorite = 1 ORDER BY lastPlayed DESC")
    fun getFavoriteGames(): Flow<List<GameInfo>>

    @Query("SELECT * FROM games WHERE isUserAdded = 1")
    fun getUserAddedGames(): Flow<List<GameInfo>>

    @Query("UPDATE games SET lastPlayed = :timestamp, totalPlayTime = totalPlayTime + :duration WHERE packageName = :packageName")
    suspend fun updatePlayTime(packageName: String, timestamp: Long, duration: Long)

    @Query("UPDATE games SET isFavorite = :isFavorite WHERE packageName = :packageName")
    suspend fun setFavorite(packageName: String, isFavorite: Boolean)
}