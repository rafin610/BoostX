package com.boostx.app.data.di

import android.content.Context
import androidx.room.Room
import com.boostx.app.data.local.BoostXDatabase
import com.boostx.app.data.local.dao.CleanupRunDao
import com.boostx.app.data.local.dao.GameDao
import com.boostx.app.data.local.dao.KeepAppDao
import com.boostx.app.data.local.dao.ProfileDao
import com.boostx.app.data.local.dao.SessionDao
import com.boostx.app.data.local.dao.SessionMemorySampleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideBoostXDatabase(
        @ApplicationContext context: Context,
    ): BoostXDatabase = Room.databaseBuilder(
        context = context,
        klass = BoostXDatabase::class.java,
        name = BoostXDatabase.DATABASE_NAME,
    )
        .addMigrations(BoostXDatabase.MIGRATION_1_2)
        .addCallback(BoostXDatabase.seedDefaultProfileCallback())
        .build()

    @Provides
    fun provideGameDao(database: BoostXDatabase): GameDao = database.gameDao()

    @Provides
    fun provideProfileDao(database: BoostXDatabase): ProfileDao = database.profileDao()

    @Provides
    fun provideSessionDao(database: BoostXDatabase): SessionDao = database.sessionDao()

    @Provides
    fun provideCleanupRunDao(database: BoostXDatabase): CleanupRunDao = database.cleanupRunDao()

    @Provides
    fun provideKeepAppDao(database: BoostXDatabase): KeepAppDao = database.keepAppDao()

    @Provides
    fun provideSessionMemorySampleDao(database: BoostXDatabase): SessionMemorySampleDao =
        database.sessionMemorySampleDao()
}
