package com.example.labcare.feature.auth.ui

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.core.auth.AuthOperationResult
import com.example.labcare.core.auth.AuthRepository
import com.example.labcare.data.catalog.UserProfileEntity
import com.example.labcare.data.catalog.UserProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        LoginUiState(
            rememberMe = authRepository.shouldRememberSession
        )
    )
    val uiState = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update {
            it.copy(email = value, emailError = null, errorMessage = null)
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, errorMessage = null)
        }
    }

    fun onRememberMeChanged(value: Boolean) {
        _uiState.update { it.copy(rememberMe = value) }
        authRepository.setShouldRememberSession(value)
    }

    fun showExternalSignInError(message: String) {
        _uiState.update { it.copy(errorMessage = message, isLoading = false) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun signInWithGoogleIdToken(idToken: String, onSuccess: () -> Unit) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = authRepository.signInWithGoogleIdToken(
                    idToken = idToken,
                    shouldRememberSession = _uiState.value.rememberMe
                )
            ) {
                AuthOperationResult.Success -> {
                    checkAndSyncAdminRole()
                    onSuccess()
                }
                is AuthOperationResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun signIn(onSuccess: () -> Unit) {
        if (_uiState.value.isLoading || !validate()) return
        val state = _uiState.value
        val email = state.email.trim()

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = authRepository.signIn(
                    email = email,
                    password = state.password,
                    shouldRememberSession = state.rememberMe
                )
            ) {
                AuthOperationResult.Success -> {
                    checkAndSyncAdminRole()
                    onSuccess()
                }
                is AuthOperationResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun checkAndSyncAdminRole() {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val userDocRef = firestore.collection("users").document(uid)
                val docSnapshot = userDocRef.get().await()
                val remoteIsAdmin = docSnapshot.getBoolean("isAdmin") == true

                val profile = userProfileRepository.observeProfile().first() ?: UserProfileEntity()
                userProfileRepository.saveProfile(profile.copy(isAdmin = remoteIsAdmin))
            }
        } catch (_: Exception) {}
    }

    fun validate(): Boolean {
        val state = _uiState.value
        val emailError = if (Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches()) {
            null
        } else {
            "Enter a valid email address"
        }
        val passwordError = if (state.password.isBlank()) "Enter your password" else null
        _uiState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                errorMessage = null
            )
        }
        return emailError == null && passwordError == null
    }
}
