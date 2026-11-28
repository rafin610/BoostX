package com.boostx.app.domain.usecase

import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.InstalledAppInfo
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.InstalledAppsRepository
import com.boostx.app.domain.repository.ProfileRepository
import javax.inject.Inject

class GetInstalledAppsUseCase @Inject constructor(
    private val installedAppsRepository: InstalledAppsRepository,
    private val gameRepository: GameRepository,
) {
    suspend operator fun invoke(): List<InstalledAppInfo> {
        val libraryPackages = gameRepository.getAllGames()
            .map { it.packageName }
            .toSet()
        return installedAppsRepository.getLaunchableApps().map { app ->
            app.copy(isAddedToLibrary = app.packageName in libraryPackages)
        }
    }
}

class ToggleLibraryGameUseCase @Inject constructor(
    private val gameRepository: GameRepository,
    private val profileRepository: ProfileRepository,
) {
    suspend fun addApp(packageName: String, name: String) {
        profileRepository.ensureDefaultProfile()
        val existing = gameRepository.getGame(packageName)
        if (existing == null) {
            gameRepository.upsertGame(
                Game(
                    packageName = packageName,
                    name = name,
                    profileId = Profile.DEFAULT_ID,
                ),
            )
        }
    }

    suspend fun removeGame(packageName: String) {
        gameRepository.deleteGame(packageName)
    }
}
