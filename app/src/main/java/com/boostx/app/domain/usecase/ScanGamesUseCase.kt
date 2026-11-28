package com.boostx.app.domain.usecase

import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.ScanGamesResult
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.InstalledAppsRepository
import com.boostx.app.domain.repository.ProfileRepository
import javax.inject.Inject

class ScanGamesUseCase @Inject constructor(
    private val gameRepository: GameRepository,
    private val profileRepository: ProfileRepository,
    private val installedAppsRepository: InstalledAppsRepository,
) {
    suspend operator fun invoke(): ScanGamesResult {
        profileRepository.ensureDefaultProfile()
        val existingPackages = gameRepository.getAllGames()
            .map { it.packageName }
            .toSet()

        val detected = installedAppsRepository.scanInstalledGames()
        val newlyAdded = detected.filter { it.packageName !in existingPackages }

        if (detected.isNotEmpty()) {
            gameRepository.upsertGames(
                detected.map { app ->
                    Game(
                        packageName = app.packageName,
                        name = app.name,
                        profileId = Profile.DEFAULT_ID,
                    )
                },
            )
        }

        return ScanGamesResult(
            addedCount = newlyAdded.size,
            totalDetectedGames = detected.size,
        )
    }
}
