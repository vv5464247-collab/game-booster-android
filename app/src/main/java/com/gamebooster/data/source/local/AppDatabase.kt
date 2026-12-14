package com.gamebooster.data.source.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.gamebooster.data.model.GameInfo
import com.gamebooster.data.model.QuickApp
import com.gamebooster.data.model.SystemStatsHistory
import com.gamebooster.data.model.SystemStatsHistory.TypeConverters as StatsTypeConverters

@Database(
    entities = [
        GameInfo::class,
        QuickApp::class,
        SystemStatsHistory::class,
        SettingsDao.SettingEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(StatsTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun quickAppDao(): QuickAppDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "game_booster_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
