package com.example.labcare.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labcare.core.auth.AuthOperationResult
import com.example.labcare.core.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val errorMessage: String? = null,
    val resetEmailSent: Boolean = false,
    val isLoading: Boolean = false
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update {
            it.copy(email = value, emailError = null, errorMessage = null, resetEmailSent = false)
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun sendResetLink() {
        if (_uiState.value.isLoading || !validate()) return
        val email = _uiState.value.email.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.sendPasswordResetEmail(email)) {
                AuthOperationResult.Success -> _uiState.update { it.copy(resetEmailSent = true) }
                is AuthOperationResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun validate(): Boolean {
        val email = _uiState.value.email.trim()
        val error = if (android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            null
        } else {
            "Enter a valid email address"
        }
        _uiState.update { it.copy(emailError = error, errorMessage = null) }
        return error == null
    }
}

data class VerifyOtpUiState(
    val code: String = "",
    val codeError: String? = null
)

class VerifyOtpViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(VerifyOtpUiState())
    val uiState = _uiState.asStateFlow()

    fun onCodeChanged(value: String) {
        _uiState.update {
            it.copy(code = value.filter(Char::isDigit).take(4), codeError = null)
        }
    }

    fun clearCode() {
        _uiState.update { it.copy(code = "", codeError = null) }
    }

    fun validate(): Boolean {
        val error = if (_uiState.value.code.length == 4) null else "Enter the 4-digit code"
        _uiState.update { it.copy(codeError = error) }
        return error == null
    }
}

data class ResetPasswordUiState(
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
)

class ResetPasswordViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState = _uiState.asStateFlow()

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, confirmPasswordError = null)
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun validate(): Boolean {
        val state = _uiState.value
        val passwordError = when {
            state.password.isBlank() -> "Enter a new password"
            state.password.length < 6 -> "Use at least 6 characters"
            else -> null
        }
        val confirmError = when {
            state.confirmPassword.isBlank() -> "Confirm your password"
            state.password != state.confirmPassword -> "Passwords do not match"
            else -> null
        }
        _uiState.update {
            it.copy(passwordError = passwordError, confirmPasswordError = confirmError)
        }
        return passwordError == null && confirmError == null
    }
}
