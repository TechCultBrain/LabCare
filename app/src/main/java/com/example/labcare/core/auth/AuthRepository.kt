package com.example.labcare.core.auth

import kotlinx.coroutines.flow.StateFlow

sealed interface AuthOperationResult {
    data object Success : AuthOperationResult
    data class Failure(val message: String) : AuthOperationResult
}

/** Authentication boundary. Implementations can use Firebase Auth or a future API. */
interface AuthRepository {
    val isAuthenticated: StateFlow<Boolean>
    val shouldRememberSession: Boolean

    fun setShouldRememberSession(shouldRemember: Boolean)

    suspend fun signIn(
        email: String,
        password: String,
        shouldRememberSession: Boolean
    ): AuthOperationResult

    suspend fun createAccount(
        email: String,
        password: String
    ): AuthOperationResult

    suspend fun sendPasswordResetEmail(email: String): AuthOperationResult

    suspend fun signInWithGoogleIdToken(
        idToken: String,
        shouldRememberSession: Boolean = true
    ): AuthOperationResult

    fun signOut()
}
