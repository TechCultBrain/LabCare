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
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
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

    private val firestore: FirebaseFirestore? = firebaseAuth?.app?.let(FirebaseFirestore::getInstance)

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
        val user = requireNotNull(auth.signInWithEmailAndPassword(email.trim(), password).await().user)
        saveUserProfile(user)
        sessionStore.setShouldRememberSession(shouldRememberSession)
        AuthOperationResult.Success
    }

    override suspend fun createAccount(
        email: String,
        password: String
    ): AuthOperationResult = withFirebaseAuth { auth ->
        val user = requireNotNull(auth.createUserWithEmailAndPassword(email.trim(), password).await().user)
        saveUserProfile(user, isNewUser = true)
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
        val result = auth.signInWithCredential(credential).await()
        val user = requireNotNull(result.user)
        saveUserProfile(user, isNewUser = result.additionalUserInfo?.isNewUser == true)
        sessionStore.setShouldRememberSession(shouldRememberSession)
        AuthOperationResult.Success
    }

    override suspend fun adminLogin(): AuthOperationResult =
        AuthOperationResult.Failure("Sign in with a Firebase account that has the admin role.")

    override fun signOut() {
        firebaseAuth?.signOut()
        mutableIsAuthenticated.value = false
        sessionStore.clearUserId()
    }

    private suspend fun saveUserProfile(user: FirebaseUser, isNewUser: Boolean = false) {
        val database = firestore ?: error("Firestore is not configured")
        val identity = mapOf(
            "uid" to user.uid,
            "email" to user.email,
            "displayName" to user.displayName,
            "photoUrl" to user.photoUrl?.toString()
        )
        val profile = if (isNewUser) identity + mapOf(
            "name" to (user.displayName ?: ""),
            "age" to "",
            "gender" to "",
            "bloodGroup" to "",
            "height" to "",
            "weight" to "",
            "profileImageUrl" to (user.photoUrl?.toString() ?: "")
        ) else identity
        database.collection("users").document(user.uid)
            .set(profile, SetOptions.merge()).await()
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
            "Sign-in succeeded, but saving the user profile failed. Check Firestore access and try again."
    }
}
