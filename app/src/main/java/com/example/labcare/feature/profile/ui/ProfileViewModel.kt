package com.example.labcare.feature.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.data.catalog.UserProfileEntity
import com.example.labcare.data.catalog.UserProfileRepository
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: UserProfileRepository
) : ViewModel() {
    val profile = profileRepository.observeProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            profileRepository.ensureProfile()
        }
    }

    fun saveProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            profileRepository.saveProfile(profile)
        }
    }
}
