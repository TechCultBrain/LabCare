package com.example.labcare.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.labcare.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

@Composable
internal fun rememberGoogleSignInLauncher(
    onIdToken: (String) -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    return remember(context, onIdToken, onError) {
        {
            coroutineScope.launch {
                try {
                    val googleIdOption = GetGoogleIdOption.Builder()
                        .setServerClientId(context.getString(R.string.default_web_client_id))
                        .setFilterByAuthorizedAccounts(false)
                        .build()
                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()
                    val credential = CredentialManager.create(context)
                        .getCredential(context, request)
                        .credential

                    val googleTokenCredential = when (credential) {
                        is CustomCredential -> {
                            if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                GoogleIdTokenCredential.createFrom(credential.data)
                            } else {
                                null
                            }
                        }
                        else -> null
                    }

                    if (googleTokenCredential == null) {
                        onError("Google sign-in did not return a Google account. Try again.")
                    } else {
                        onIdToken(googleTokenCredential.idToken)
                    }
                } catch (exception: Exception) {
                    onError(exception.message ?: "Google sign-in could not be completed. Try again.")
                }
            }
        }
    }
}
