package com.example.labcare.core.auth

/** Stores local UI preferences and a non-secret mirror of the Firebase user ID. */
interface AuthSessionStore {
    val shouldRememberSession: Boolean

    fun setShouldRememberSession(shouldRemember: Boolean)
    fun saveUserId(userId: String)
    fun clearUserId()
}
