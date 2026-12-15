package com.example.labcare.data.auth

import android.content.Context
import androidx.core.content.edit
import com.example.labcare.core.auth.AuthSessionStore

class SharedPreferencesAuthRepository(context: Context) : AuthSessionStore {
    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    init {
        preferences.edit { remove(KEY_REMEMBERED_EMAIL) }
    }

    override val shouldRememberSession: Boolean
        get() = preferences.getBoolean(KEY_REMEMBER_SESSION, true)

    override fun setShouldRememberSession(shouldRemember: Boolean) {
        preferences.edit { putBoolean(KEY_REMEMBER_SESSION, shouldRemember) }
    }

    override fun saveUserId(userId: String) {
        preferences.edit { putString(KEY_USER_ID, userId) }
    }

    override fun clearUserId() {
        preferences.edit { remove(KEY_USER_ID) }
    }

    override fun isUserAdmin(): Boolean {
        return preferences.getString(KEY_USER_ID, null) == "admin_user_id"
    }

    override fun hasSavedUser(): Boolean {
        return preferences.getString(KEY_USER_ID, null) != null
    }

    private companion object {
        const val PREFERENCES_NAME = "auth_session"
        const val KEY_USER_ID = "firebase_user_id"
        const val KEY_REMEMBER_SESSION = "remember_session"
        const val KEY_REMEMBERED_EMAIL = "remembered_email"
    }
}
