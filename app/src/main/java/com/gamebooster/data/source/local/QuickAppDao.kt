package com.gamebooster.data.source.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gamebooster.data.model.QuickApp
import kotlinx.coroutines.flow.Flow

@Dao
interface QuickAppDao {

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

    @Query("SELECT COUNT(*) FROM quick_apps WHERE isEnabled = 1")
    suspend fun getEnabledCount(): Int
}