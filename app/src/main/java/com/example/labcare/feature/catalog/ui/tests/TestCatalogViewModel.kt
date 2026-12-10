package com.example.labcare.feature.catalog.ui.tests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.data.catalog.TestCatalogRepository
import com.example.labcare.data.catalog.TestEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TestCatalogViewModel(
    private val repository: TestCatalogRepository
) : ViewModel() {
    val tests = repository.observeTests()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val selectedTests = repository.observeSelectedTests()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _addingTestIds = MutableStateFlow<Set<String>>(emptySet())
    val addingTestIds = _addingTestIds.asStateFlow()

    init {
        viewModelScope.launch { repository.ensureSeedCatalog() }
    }

    fun observeTest(testId: String) = repository.observeTest(testId)

    fun addToSelectedTests(test: TestEntity) {
        if (test.id in _addingTestIds.value || selectedTests.value.any { it.id == test.id }) return
        _addingTestIds.value += test.id
        viewModelScope.launch {
            try {
                repository.addToSelectedTests(test.id)
            } finally {
                _addingTestIds.value -= test.id
            }
        }
    }

    fun removeFromSelectedTests(test: TestEntity) {
        viewModelScope.launch { repository.removeFromSelectedTests(test.id) }
    }
}
