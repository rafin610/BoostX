package com.boostx.app.domain.usecase

import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.InstalledAppInfo
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.InstalledAppsRepository
import com.boostx.app.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanGamesUseCaseTest {

    @Test
    fun invoke_addsOnlyNewGamesAndPreservesExistingPlayHistoryAndProfile() = runTest {
        val existingGame = Game(
            packageName = "com.riotgames.league.wildrift",
            name = "Old Name",
            lastPlayedAt = 1_700_000_000_000L,
            totalPlayMs = 900_000L,
            profileId = 2L,
        )
        val gameRepo = FakeGameRepo(initialGames = listOf(existingGame))
        val profileRepo = FakeProfileRepo()
        val appsRepo = FakeInstalledAppsRepo(
            detectedGames = listOf(
                InstalledAppInfo("com.riotgames.league.wildrift", "Wild Rift", isGameCategory = true),
                InstalledAppInfo("com.miHoYo.GenshinImpact", "Genshin Impact", isGameCategory = true),
            ),
        )
        val useCase = ScanGamesUseCase(gameRepo, profileRepo, appsRepo)

        val result = useCase()

        assertTrue(profileRepo.ensuredDefault)
        assertEquals(1, result.addedCount)
        assertEquals(2, result.totalDetectedGames)

        val savedExisting = gameRepo.getGame("com.riotgames.league.wildrift")
        assertEquals("Wild Rift", savedExisting?.name)
        assertEquals(2L, savedExisting?.profileId)
        assertEquals(900_000L, savedExisting?.totalPlayMs)

        val savedNew = gameRepo.getGame("com.miHoYo.GenshinImpact")
        assertEquals("Genshin Impact", savedNew?.name)
        assertEquals(Profile.DEFAULT_ID, savedNew?.profileId)
    }

    @Test
    fun invoke_returnsZeroAddedWhenNoNewGamesExist() = runTest {
        val gameRepo = FakeGameRepo(
            initialGames = listOf(
                Game(packageName = "com.example.chess", name = "Chess"),
            ),
        )
        val profileRepo = FakeProfileRepo()
        val appsRepo = FakeInstalledAppsRepo(
            detectedGames = listOf(
                InstalledAppInfo("com.example.chess", "Chess", isGameCategory = true),
            ),
        )
        val useCase = ScanGamesUseCase(gameRepo, profileRepo, appsRepo)

        val result = useCase()

        assertEquals(0, result.addedCount)
        assertEquals(1, result.totalDetectedGames)
    }

    private class FakeGameRepo(initialGames: List<Game>) : GameRepository {
        private val games = LinkedHashMap<String, Game>().apply {
            initialGames.forEach { put(it.packageName, it) }
        }
        private val flow = MutableStateFlow(games.values.toList())

        override fun observeGames(): Flow<List<Game>> = flow
        override fun observeMostRecentGame(): Flow<Game?> = flow.map { it.firstOrNull() }
        override suspend fun getGame(packageName: String): Game? = games[packageName]
        override suspend fun getAllGames(): List<Game> = games.values.toList()

        override suspend fun upsertGame(game: Game) {
            games[game.packageName] = game
            flow.value = games.values.toList()
        }

        override suspend fun upsertGames(games: List<Game>) {
            for (incoming in games) {
                val existing = this.games[incoming.packageName]
                this.games[incoming.packageName] = if (existing != null) {
                    existing.copy(name = incoming.name)
                } else {
                    incoming
                }
            }
            flow.value = this.games.values.toList()
        }

        override suspend fun assignProfile(packageName: String, profileId: Long) {
            games[packageName]?.let { games[packageName] = it.copy(profileId = profileId) }
        }

        override suspend fun recordSessionPlayed(packageName: String, endedAt: Long, durationMs: Long) = Unit

        override suspend fun deleteGame(packageName: String) {
            games.remove(packageName)
            flow.value = games.values.toList()
        }
    }

    private class FakeProfileRepo : ProfileRepository {
        var ensuredDefault = false
        private val defaultProfile = Profile.createDefault()

        override fun observeProfiles(): Flow<List<Profile>> = MutableStateFlow(listOf(defaultProfile))
        override fun observeProfile(profileId: Long): Flow<Profile?> = MutableStateFlow(defaultProfile)
        override suspend fun ensureDefaultProfile(): Profile {
            ensuredDefault = true
            return defaultProfile
        }
        override suspend fun getDefaultProfile(): Profile = defaultProfile
        override suspend fun getProfile(profileId: Long): Profile? = defaultProfile
        override suspend fun getProfileForGame(packageName: String): Profile = defaultProfile
        override suspend fun saveProfile(profile: Profile): Long = profile.id
        override suspend fun saveGameCustomProfile(packageName: String, gameName: String, profile: Profile): Long = 2L
        override suspend fun deleteCustomProfile(profileId: Long) = Unit
    }

    private class FakeInstalledAppsRepo(
        private val detectedGames: List<InstalledAppInfo>,
    ) : InstalledAppsRepository {
        override suspend fun getLaunchableApps(): List<InstalledAppInfo> = detectedGames
        override suspend fun scanInstalledGames(): List<InstalledAppInfo> = detectedGames
        override fun isPackageInstalled(packageName: String): Boolean =
            detectedGames.any { it.packageName == packageName }
        override fun launchApp(packageName: String): Boolean = true
    }
}
