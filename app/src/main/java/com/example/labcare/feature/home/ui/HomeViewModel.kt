package com.example.labcare.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.data.catalog.HomeContentRepository
import com.example.labcare.data.catalog.TestCatalogRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    testCatalogRepository: TestCatalogRepository,
    private val homeContentRepository: HomeContentRepository
) : ViewModel() {
    val tests = testCatalogRepository.observeTests()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val advertisements = homeContentRepository.observeAdvertisements()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val packages = homeContentRepository.observePackages()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun observePackage(packageId: String) = homeContentRepository.observePackage(packageId)

    init {
        viewModelScope.launch {
            testCatalogRepository.ensureSeedCatalog()
            homeContentRepository.ensureSeedHomeContent()
        }
    }
}
