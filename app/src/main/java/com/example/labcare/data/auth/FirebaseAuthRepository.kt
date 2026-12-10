package com.example.labcare.data.auth

import android.content.Context
import com.example.labcare.core.auth.AuthOperationResult
import com.example.labcare.core.auth.AuthRepository
import com.example.labcare.core.auth.AuthSessionStore
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    context: Context,
    private val sessionStore: AuthSessionStore
) : AuthRepository {
    private val firebaseAuth: FirebaseAuth? = runCatching {
        val app = FirebaseApp.getApps(context).firstOrNull()
            ?: FirebaseApp.initializeApp(context)
        app?.let(FirebaseAuth::getInstance)
    }.getOrNull()

    private val mutableIsAuthenticated = MutableStateFlow(
        firebaseAuth?.currentUser != null && sessionStore.shouldRememberSession
    )

    override val isAuthenticated: StateFlow<Boolean> = mutableIsAuthenticated.asStateFlow()
    override val shouldRememberSession: Boolean
        get() = sessionStore.shouldRememberSession

    override fun setShouldRememberSession(shouldRemember: Boolean) {
        sessionStore.setShouldRememberSession(shouldRemember)
    }

    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        mutableIsAuthenticated.value = user != null
        if (user == null) {
            sessionStore.clearUserId()
        } else {
            sessionStore.saveUserId(user.uid)
        }
    }

    init {
        if (firebaseAuth?.currentUser != null && !sessionStore.shouldRememberSession) {
            firebaseAuth.signOut()
        }
        firebaseAuth?.addAuthStateListener(authStateListener)
        if (firebaseAuth == null) sessionStore.clearUserId()
    }

    override suspend fun signIn(
        email: String,
        password: String,
        shouldRememberSession: Boolean
    ): AuthOperationResult = withFirebaseAuth { auth ->
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        sessionStore.setShouldRememberSession(shouldRememberSession)
        AuthOperationResult.Success
    }

    override suspend fun createAccount(
        email: String,
        password: String
    ): AuthOperationResult = withFirebaseAuth { auth ->
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
        sessionStore.setShouldRememberSession(true)
        AuthOperationResult.Success
    }

    override suspend fun sendPasswordResetEmail(email: String): AuthOperationResult =
        withFirebaseAuth { auth ->
            auth.sendPasswordResetEmail(email.trim()).await()
            AuthOperationResult.Success
        }

    override suspend fun signInWithGoogleIdToken(
        idToken: String,
        shouldRememberSession: Boolean
    ): AuthOperationResult = withFirebaseAuth { auth ->
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).await()
        sessionStore.setShouldRememberSession(shouldRememberSession)
        AuthOperationResult.Success
    }

    override fun signOut() {
        firebaseAuth?.signOut()
        if (firebaseAuth == null) {
            mutableIsAuthenticated.value = false
            sessionStore.clearUserId()
        }
    }

    private suspend fun withFirebaseAuth(
        operation: suspend (FirebaseAuth) -> AuthOperationResult
    ): AuthOperationResult {
        val auth = firebaseAuth
            ?: return AuthOperationResult.Failure(
                "Firebase is not configured. Add google-services.json and enable Email/Password sign-in in Firebase Console."
            )

        return try {
            operation(auth)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            AuthOperationResult.Failure(exception.toUserMessage())
        }
    }

    private fun Exception.toUserMessage(): String = when (this) {
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException ->
            "The email or password is incorrect. Check your details and try again."
        is FirebaseAuthUserCollisionException ->
            "An account already exists with this email address."
        is FirebaseAuthWeakPasswordException ->
            "Choose a stronger password with at least 6 characters."
        else ->
            "Authentication failed. Check your connection and try again."
    }
}
