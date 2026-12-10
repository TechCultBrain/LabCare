package com.example.labcare.data.catalog

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

interface UserProfileRepository {
    fun observeProfile(): Flow<UserProfileEntity?>
    suspend fun ensureProfile()
    suspend fun saveProfile(profile: UserProfileEntity)
}

class RoomUserProfileRepository(
    private val dao: TestCatalogDao
) : UserProfileRepository {
    override fun observeProfile() = dao.observeUserProfile()

    override suspend fun ensureProfile() {
        if (dao.observeUserProfile().first() == null) {
            dao.saveUserProfile(UserProfileEntity())
        }
    }

    override suspend fun saveProfile(profile: UserProfileEntity) {
        dao.saveUserProfile(profile)
    }
}
