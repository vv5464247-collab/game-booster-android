package com.gamebooster.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.gamebooster.data.source.local.{AppDatabase, GameDao, QuickAppDao, SettingsDao}
import com.gamebooster.data.repository.{GameRepository, GameRepositoryImpl, SettingsRepository, SettingsRepositoryImpl, SystemStatsRepository, SystemStatsRepositoryImpl}
import com.gamebooster.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@Suppress("UNUSED_PARAMETER") application: Application): AppDatabase {
        return Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "game_booster_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideGameDao(database: AppDatabase): GameDao = database.gameDao()

    @Provides
    @Singleton
    fun provideSettingsDao(database: AppDatabase): SettingsDao = database.settingsDao()

    @Provides
    @Singleton
    fun provideQuickAppDao(database: AppDatabase): QuickAppDao = database.quickAppDao()

    @Provides
    @Singleton
    fun provideGameRepository(gameDao: GameDao): GameRepository = GameRepositoryImpl(gameDao)

    @Provides
    @Singleton
    fun provideSettingsRepository(settingsDao: SettingsDao): SettingsRepository = SettingsRepositoryImpl(settingsDao)

    @Provides
    @Singleton
    fun provideSystemStatsRepository(context: Context): SystemStatsRepository = SystemStatsRepositoryImpl(context)

    // Use Cases
    @Provides
    @Singleton
    fun provideGetGamesUseCase(repository: GameRepository): GetGamesUseCase = GetGamesUseCase(repository)

    @Provides
    @Singleton
    fun provideBoostAndLaunchUseCase(
        gameRepository: GameRepository,
        systemStatsRepository: SystemStatsRepository
    ): BoostAndLaunchUseCase = BoostAndLaunchUseCase(gameRepository, systemStatsRepository)

    @Provides
    @Singleton
    fun provideOptimizeRamUseCase(systemStatsRepository: SystemStatsRepository): OptimizeRamUseCase = OptimizeRamUseCase(systemStatsRepository)

    @Provides
    @Singleton
    fun provideToggleGameModeUseCase(systemStatsRepository: SystemStatsRepository): ToggleGameModeUseCase = ToggleGameModeUseCase(systemStatsRepository)

    @Provides
    @Singleton
    fun provideManageQuickAppsUseCase(settingsRepository: SettingsRepository): ManageQuickAppsUseCase = ManageQuickAppsUseCase(settingsRepository)

    @Provides
    @Singleton
    fun provideNetworkFirewallUseCase(context: Context): NetworkFirewallUseCase = NetworkFirewallUseCase(context)
}