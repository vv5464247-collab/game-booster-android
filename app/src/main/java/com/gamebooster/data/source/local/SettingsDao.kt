package com.gamebooster.data.source.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import com.gamebooster.data.model.QuickApp
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {

    // Quick Apps
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickApp(app: QuickApp)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickApps(apps: List<QuickApp>)

    @Update
    suspend fun updateQuickApp(app: QuickApp)

    @Query("SELECT * FROM quick_apps ORDER BY slotIndex ASC")
    fun getAllQuickApps(): Flow<List<QuickApp>>

    @Query("SELECT * FROM quick_apps WHERE slotIndex = :slotIndex")
    suspend fun getQuickApp(slotIndex: Int): QuickApp?

    @Query("DELETE FROM quick_apps WHERE slotIndex = :slotIndex")
    suspend fun clearQuickAppSlot(slotIndex: Int)

    @Query("DELETE FROM quick_apps WHERE packageName = :packageName")
    suspend fun removeQuickApp(packageName: String)

    // Settings key-value
    @Query("SELECT value FROM settings WHERE key = :key")
    suspend fun getString(key: String): String?

    @Query("SELECT value FROM settings WHERE key = :key")
    suspend fun getLong(key: String): Long?

    @Query("SELECT value FROM settings WHERE key = :key")
    suspend fun getInt(key: String): Int?

    @Query("SELECT value FROM settings WHERE key = :key")
    suspend fun getBoolean(key: String): Boolean?

    @Query("INSERT OR REPLACE INTO settings (key, value) VALUES (:key, :value)")
    suspend fun putString(key: String, value: String)

    @Query("INSERT OR REPLACE INTO settings (key, value) VALUES (:key, :value)")
    suspend fun putLong(key: String, value: Long)

    @Query("INSERT OR REPLACE INTO settings (key, value) VALUES (:key, :value)")
    suspend fun putInt(key: String, value: Int)

    @Query("INSERT OR REPLACE INTO settings (key, value) VALUES (:key, :value)")
    suspend fun putBoolean(key: String, value: Boolean)

    @Query("DELETE FROM settings WHERE key = :key")
    suspend fun removeSetting(key: String)

    @Query("SELECT * FROM settings")
    fun getAllSettings(): Flow<List<SettingEntity>>

    // Settings table entity
    @Entity(tableName = "settings")
    data class SettingEntity(
        @PrimaryKey val key: String,
        val value: String
    )
}
