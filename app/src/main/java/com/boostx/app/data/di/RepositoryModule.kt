package com.boostx.app.data.di

import com.boostx.app.data.analytics.FirebaseAnalyticsTracker
import com.boostx.app.data.local.datastore.AppSettingsDataStore
import com.boostx.app.data.local.datastore.KeepListSeedStore
import com.boostx.app.data.repository.AppPreferencesRepositoryImpl
import com.boostx.app.data.repository.DeviceTelemetryRepositoryImpl
import com.boostx.app.data.repository.GameRepositoryImpl
import com.boostx.app.data.repository.InstalledAppsRepositoryImpl
import com.boostx.app.data.repository.MemoryRepositoryImpl
import com.boostx.app.data.repository.ProfileRepositoryImpl
import com.boostx.app.data.repository.SessionRepositoryImpl
import com.boostx.app.data.shizuku.AndroidShizukuMemoryGateway
import com.boostx.app.data.source.AndroidMemoryCleanupGateway
import com.boostx.app.data.source.AndroidSystemSettingsController
import com.boostx.app.data.source.AndroidUsageAccessChecker
import com.boostx.app.data.source.AppIconLoader
import com.boostx.app.data.source.AppIconSource
import com.boostx.app.data.source.MemoryDataSource
import com.boostx.app.data.source.MemoryInfoSource
import com.boostx.app.data.source.SystemTimeProvider
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.DeviceTelemetryRepository
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.InstalledAppsRepository
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.repository.SessionRepository
import com.boostx.app.domain.repository.ShizukuMemoryGateway
import com.boostx.app.domain.repository.SystemSettingsController
import com.boostx.app.domain.repository.TimeProvider
import com.boostx.app.domain.repository.UsageAccessChecker
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindAppPreferencesRepository(
        impl: AppPreferencesRepositoryImpl,
    ): AppPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindKeepListSeedStore(
        impl: AppSettingsDataStore,
    ): KeepListSeedStore

    @Binds
    @Singleton
    abstract fun bindMemoryDataSource(
        impl: MemoryInfoSource,
    ): MemoryDataSource

    @Binds
    @Singleton
    abstract fun bindMemoryRepository(
        impl: MemoryRepositoryImpl,
    ): MemoryRepository

    @Binds
    @Singleton
    abstract fun bindMemoryCleanupGateway(
        impl: AndroidMemoryCleanupGateway,
    ): MemoryCleanupGateway

    @Binds
    @Singleton
    abstract fun bindTimeProvider(
        impl: SystemTimeProvider,
    ): TimeProvider

    @Binds
    @Singleton
    abstract fun bindAppIconLoader(
        impl: AppIconSource,
    ): AppIconLoader

    @Binds
    @Singleton
    abstract fun bindUsageAccessChecker(
        impl: AndroidUsageAccessChecker,
    ): UsageAccessChecker

    @Binds
    @Singleton
    abstract fun bindDeviceTelemetryRepository(
        impl: DeviceTelemetryRepositoryImpl,
    ): DeviceTelemetryRepository

    @Binds
    @Singleton
    abstract fun bindInstalledAppsRepository(
        impl: InstalledAppsRepositoryImpl,
    ): InstalledAppsRepository

    @Binds
    @Singleton
    abstract fun bindSystemSettingsController(
        impl: AndroidSystemSettingsController,
    ): SystemSettingsController

    @Binds
    @Singleton
    abstract fun bindShizukuMemoryGateway(
        impl: AndroidShizukuMemoryGateway,
    ): ShizukuMemoryGateway

    @Binds
    @Singleton
    abstract fun bindAnalyticsTracker(
        impl: FirebaseAnalyticsTracker,
    ): AnalyticsTracker
}
