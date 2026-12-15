package com.example.labcare.data.catalog

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.first

interface UserProfileRepository {
    fun observeProfile(): Flow<UserProfileEntity?>
    suspend fun ensureProfile()
    suspend fun saveProfile(profile: UserProfileEntity)
}

class RoomUserProfileRepository(
    private val dao: TestCatalogDao,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : UserProfileRepository {
    override fun observeProfile() = dao.observeUserProfile()

    override suspend fun ensureProfile() {
        if (dao.observeUserProfile().first() == null) {
            dao.saveUserProfile(UserProfileEntity())
        }
    }

    override suspend fun saveProfile(profile: UserProfileEntity) {
        val uid = auth.currentUser?.uid ?: error("Sign in to update your profile.")
        val previous = dao.observeUserProfile().first()
        val bioChanged = previous == null ||
            previous.name != profile.name || previous.age != profile.age ||
            previous.gender != profile.gender || previous.bloodGroup != profile.bloodGroup ||
            previous.height != profile.height || previous.weight != profile.weight ||
            previous.profileImageUrl != profile.profileImageUrl
        if (bioChanged) {
            firestore.collection("users").document(uid).set(
                mapOf(
                    "name" to profile.name,
                    "age" to profile.age,
                    "gender" to profile.gender,
                    "bloodGroup" to profile.bloodGroup,
                    "height" to profile.height,
                    "weight" to profile.weight,
                    "profileImageUrl" to profile.profileImageUrl
                ),
                SetOptions.merge()
            ).await()
        }
        dao.saveUserProfile(profile)
    }
}
