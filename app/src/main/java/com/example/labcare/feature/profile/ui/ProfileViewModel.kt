package com.example.labcare.feature.profile.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.core.auth.AuthRepository
import com.example.labcare.data.catalog.UserProfileEntity
import com.example.labcare.data.catalog.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: UserProfileRepository,
    private val authRepository: AuthRepository,
    private val remoteProfileRepository: com.example.labcare.data.catalog.ProfileRemoteRepository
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
            try {
                remoteProfileRepository.syncAdminRole()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uploadError.value = error.message ?: "Could not refresh profile permissions."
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
        if (_isUploadingImage.value) return
        viewModelScope.launch {
            _isUploadingImage.value = true
            _uploadError.value = null
            try {
                remoteProfileRepository.uploadProfileImage(uri)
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
