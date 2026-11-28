package com.boostx.app.data.repository

import androidx.room.withTransaction
import com.boostx.app.data.local.BoostXDatabase
import com.boostx.app.data.local.dao.GameDao
import com.boostx.app.data.local.dao.ProfileDao
import com.boostx.app.data.local.entity.ProfileEntity
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.repository.ProfileRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val database: BoostXDatabase,
    private val profileDao: ProfileDao,
    private val gameDao: GameDao,
) : ProfileRepository {
    override fun observeProfiles(): Flow<List<Profile>> =
        profileDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeProfile(profileId: Long): Flow<Profile?> =
        profileDao.observeById(profileId).map { it?.toDomain() }

    override suspend fun ensureDefaultProfile(): Profile {
        val default = Profile.createDefault()
        profileDao.insertIgnore(ProfileEntity.fromDomain(default))
        return profileDao.getById(Profile.DEFAULT_ID)?.toDomain() ?: default
    }

    override suspend fun getDefaultProfile(): Profile =
        profileDao.getById(Profile.DEFAULT_ID)?.toDomain() ?: ensureDefaultProfile()

    override suspend fun getProfile(profileId: Long): Profile? =
        profileDao.getById(profileId)?.toDomain()

    override suspend fun getProfileForGame(packageName: String): Profile {
        val game = gameDao.getByPackage(packageName)
        val profileId = game?.profileId ?: Profile.DEFAULT_ID
        return profileDao.getById(profileId)?.toDomain() ?: getDefaultProfile()
    }

    override suspend fun saveProfile(profile: Profile): Long {
        val normalized = if (profile.id == Profile.DEFAULT_ID) {
            profile.copy(name = Profile.DEFAULT_NAME)
        } else {
            profile
        }
        val rowId = profileDao.upsert(ProfileEntity.fromDomain(normalized))
        return if (rowId > 0L) rowId else normalized.id
    }

    override suspend fun saveGameCustomProfile(
        packageName: String,
        gameName: String,
        profile: Profile,
    ): Long = database.withTransaction {
        val targetEntity = if (profile.id <= Profile.DEFAULT_ID) {
            ProfileEntity.fromDomain(
                profile.copy(
                    id = 0L,
                    name = gameName,
                ),
            )
        } else {
            ProfileEntity.fromDomain(
                profile.copy(name = gameName),
            )
        }
        val rowId = profileDao.upsert(targetEntity)
        val savedId = if (rowId > 0L) rowId else targetEntity.id
        gameDao.updateProfileId(packageName = packageName, profileId = savedId)
        savedId
    }

    override suspend fun deleteCustomProfile(profileId: Long) {
        if (profileId <= Profile.DEFAULT_ID) return
        database.withTransaction {
            gameDao.resetProfileToDefault(
                oldProfileId = profileId,
                defaultProfileId = Profile.DEFAULT_ID,
            )
            profileDao.deleteNonDefault(
                id = profileId,
                protectedDefaultId = Profile.DEFAULT_ID,
            )
        }
    }
}
