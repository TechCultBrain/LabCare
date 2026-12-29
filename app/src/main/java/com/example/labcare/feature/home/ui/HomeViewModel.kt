package com.example.labcare.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.data.catalog.HomeContentRepository
import com.example.labcare.data.catalog.NotificationRepository
import com.example.labcare.data.catalog.TestCatalogRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class HomeViewModel(
    testCatalogRepository: TestCatalogRepository,
    private val homeContentRepository: HomeContentRepository,
    notificationRepository: NotificationRepository
) : ViewModel() {
    private val _isLoading = kotlinx.coroutines.flow.MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    val tests = testCatalogRepository.observeTests()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val advertisements = homeContentRepository.observeAdvertisements()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val packages = homeContentRepository.observePackages()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val unreadNotificationCount = notificationRepository.observeUnreadCount()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    fun observePackage(packageId: String) = homeContentRepository.observePackage(packageId)

    init {
        viewModelScope.launch {
            try {
                kotlinx.coroutines.withTimeoutOrNull(10_000.milliseconds) {
                    testCatalogRepository.ensureSeedCatalog()
                    homeContentRepository.ensureSeedHomeContent()
                    // TEMPORARY CODE: Automatically uploads/writes tests and packages to Firestore when opening the home screen.
                    // This can be cleared/removed after uploading.
                    //homeContentRepository.seedFirestoreCollections()
                }
            } finally {
                _isLoading.value = false
            }
            notificationRepository.ensureSeedNotifications()
        }
    }
}
