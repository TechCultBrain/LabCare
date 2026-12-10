package com.example.labcare.feature.cart.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.data.catalog.CartItem
import com.example.labcare.data.catalog.CartRepository
import com.example.labcare.data.catalog.CheckoutReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(
    private val repository: CartRepository
) : ViewModel() {
    val items = repository.observeCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _addingPackageIds = MutableStateFlow<Set<String>>(emptySet())
    val addingPackageIds = _addingPackageIds.asStateFlow()

    private val _checkoutReceipt = MutableStateFlow<CheckoutReceipt?>(null)
    val checkoutReceipt: StateFlow<CheckoutReceipt?> = _checkoutReceipt.asStateFlow()

    private val _isCheckingOut = MutableStateFlow(false)
    val isCheckingOut: StateFlow<Boolean> = _isCheckingOut.asStateFlow()

    private val _checkoutError = MutableStateFlow<String?>(null)
    val checkoutError: StateFlow<String?> = _checkoutError.asStateFlow()

    fun addPackage(packageId: String) {
        if (packageId in _addingPackageIds.value) return
        _addingPackageIds.value += packageId
        viewModelScope.launch {
            try {
                repository.addPackage(packageId)
            } finally {
                _addingPackageIds.value -= packageId
            }
        }
    }

    fun remove(item: CartItem) {
        viewModelScope.launch { repository.removeItem(item.type, item.id) }
    }

    fun placeOrder() {
        if (_isCheckingOut.value) return
        val currentItems = items.value
        if (currentItems.isEmpty()) {
            _checkoutError.value = "Your cart is empty."
            return
        }
        viewModelScope.launch {
            _isCheckingOut.value = true
            _checkoutError.value = null
            _checkoutReceipt.value = null
            runCatching { repository.checkout(currentItems) }
                .onSuccess { _checkoutReceipt.value = it }
                .onFailure { _checkoutError.value = it.message ?: "Checkout could not be completed." }
            _isCheckingOut.value = false
        }
    }

    fun dismissCheckoutResult() {
        _checkoutReceipt.value = null
        _checkoutError.value = null
    }
}
