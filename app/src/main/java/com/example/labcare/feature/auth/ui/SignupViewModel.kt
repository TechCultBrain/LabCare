package com.example.labcare.feature.auth.ui

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.core.auth.AuthOperationResult
import com.example.labcare.core.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignupUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val termsError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class SignupViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignupUiState())
    val uiState = _uiState.asStateFlow()

    fun onEmailChanged(value: String) = _uiState.update {
        it.copy(email = value, emailError = null, errorMessage = null)
    }

    fun onPasswordChanged(value: String) = _uiState.update {
        it.copy(password = value, passwordError = null, confirmPasswordError = null, errorMessage = null)
    }

    fun onConfirmPasswordChanged(value: String) = _uiState.update {
        it.copy(confirmPassword = value, confirmPasswordError = null, errorMessage = null)
    }

    fun onTermsAcceptedChanged(value: Boolean) = _uiState.update {
        it.copy(termsAccepted = value, termsError = null)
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
            when (val result = authRepository.signInWithGoogleIdToken(idToken)) {
                AuthOperationResult.Success -> onSuccess()
                is AuthOperationResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun togglePasswordVisibility() = _uiState.update {
        it.copy(passwordVisible = !it.passwordVisible)
    }

    fun createAccount(onSuccess: () -> Unit) {
        if (_uiState.value.isLoading || !validate()) return
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = authRepository.createAccount(
                    email = state.email.trim(),
                    password = state.password
                )
            ) {
                AuthOperationResult.Success -> onSuccess()
                is AuthOperationResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun validate(): Boolean {
        val state = _uiState.value
        val emailError = if (Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches()) {
            null
        } else {
            "Enter a valid email address"
        }
        val passwordError = when {
            state.password.isBlank() -> "Enter a password"
            state.password.length < 6 -> "Use at least 6 characters"
            else -> null
        }
        val confirmPasswordError = when {
            state.confirmPassword.isBlank() -> "Confirm your password"
            state.confirmPassword != state.password -> "Passwords do not match"
            else -> null
        }
        val termsError = if (state.termsAccepted) null else "Accept the terms to continue"

        _uiState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
                termsError = termsError,
                errorMessage = null
            )
        }
        return emailError == null &&
            passwordError == null &&
            confirmPasswordError == null &&
            termsError == null
    }
}
