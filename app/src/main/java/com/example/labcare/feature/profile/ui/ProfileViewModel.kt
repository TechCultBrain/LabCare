package com.example.labcare.feature.profile.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.core.auth.AuthRepository
import com.example.labcare.data.catalog.UserProfileEntity
import com.example.labcare.data.catalog.UserProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: UserProfileRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    val profile = profileRepository.observeProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    private val _uploadError = MutableStateFlow<String?>(null)
    val uploadError = _uploadError.asStateFlow()
    private val _isUploadingImage = MutableStateFlow(false)
    val isUploadingImage = _isUploadingImage.asStateFlow()

    init {
        viewModelScope.launch {
            profileRepository.ensureProfile()
        }
    }

    fun refreshAdminRole() {
        viewModelScope.launch {
            val user = FirebaseAuth.getInstance().currentUser
            val isAdmin = if (user == null) {
                false
            } else {
                try {
                    FirebaseFirestore.getInstance().collection("users")
                        .document(user.uid).get().await().getBoolean("isAdmin") == true
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    false
                }
            }
            val currentProfile = profileRepository.observeProfile().first() ?: UserProfileEntity()
            if (currentProfile.isAdmin != isAdmin) {
                profileRepository.saveProfile(currentProfile.copy(isAdmin = isAdmin))
            }
        }
    }

    fun saveProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            try {
                profileRepository.saveProfile(profile)
                _uploadError.value = null
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                _uploadError.value = exception.localizedMessage ?: "Profile update failed."
            }
        }
    }

    fun uploadProfileImage(uri: Uri) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            _uploadError.value = "Sign in to update your photo."
            return
        }
        viewModelScope.launch {
            _isUploadingImage.value = true
            _uploadError.value = null
            try {
                val imageRef = FirebaseStorage.getInstance().reference
                    .child("users/$uid/profile/avatar")
                imageRef.putFile(uri).await()
                val downloadUrl = imageRef.downloadUrl.await().toString()
                val current = profileRepository.observeProfile().first() ?: UserProfileEntity()
                profileRepository.saveProfile(current.copy(profileImageUrl = downloadUrl))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                _uploadError.value = exception.localizedMessage ?: "Photo upload failed."
            } finally {
                _isUploadingImage.value = false
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
    }
}
