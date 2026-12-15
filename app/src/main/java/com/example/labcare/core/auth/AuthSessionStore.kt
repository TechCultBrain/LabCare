package com.example.labcare.core.auth

interface AuthSessionStore {
    val shouldRememberSession: Boolean

    fun setShouldRememberSession(shouldRemember: Boolean)
    fun saveUserId(userId: String)
    fun clearUserId()
    fun isUserAdmin(): Boolean
    fun hasSavedUser(): Boolean
}
