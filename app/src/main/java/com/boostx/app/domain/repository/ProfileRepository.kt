package com.boostx.app.domain.repository

import com.boostx.app.domain.model.Profile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observeProfiles(): Flow<List<Profile>>
    fun observeProfile(profileId: Long): Flow<Profile?>
    suspend fun ensureDefaultProfile(): Profile
    suspend fun getDefaultProfile(): Profile
    suspend fun getProfile(profileId: Long): Profile?
    suspend fun getProfileForGame(packageName: String): Profile
    suspend fun saveProfile(profile: Profile): Long
    suspend fun saveGameCustomProfile(packageName: String, gameName: String, profile: Profile): Long
    suspend fun deleteCustomProfile(profileId: Long)
}
