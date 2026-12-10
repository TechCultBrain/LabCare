package com.example.labcare.feature.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.labcare.R
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.labcare.ui.components.LabCareButton
import com.example.labcare.ui.components.LabCareOutlinedButton
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    onForgotPassword: () -> Unit,
    onBackClick:()-> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val googleSignIn = rememberGoogleSignInLauncher(
        onIdToken = { viewModel.signInWithGoogleIdToken(it, onLogin) },
        onError = viewModel::showExternalSignInError
    )

    AuthSnackbarLayout(
        errorMessage = state.errorMessage,
        onErrorShown = viewModel::clearErrorMessage
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.surface)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                onBackClick()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.onSurface
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.app_name),
            color = colors.onSurface,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(32.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Hello",
                color = colors.onSurface,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Please enter your email and password to access app",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(20.dp))
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outline,
            focusedLabelColor = colors.primary,
            cursorColor = colors.primary
        )
        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            leadingIcon = {
                Icon(Icons.Outlined.Email, contentDescription = null, tint = colors.onSurfaceVariant)
            },
            singleLine = true,
            isError = state.emailError != null,
            supportingText = state.emailError?.let { message -> { Text(message) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            colors = fieldColors
        )

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            leadingIcon = {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.onSurfaceVariant)
            },
            trailingIcon = {
                IconButton(onClick = viewModel::togglePasswordVisibility) {
                    Icon(
                        imageVector = if (state.passwordVisible) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = if (state.passwordVisible) {
                            "Hide password"
                        } else {
                            "Show password"
                        },
                        tint = colors.onSurfaceVariant
                    )
                }
            },
            singleLine = true,
            isError = state.passwordError != null,
            supportingText = state.passwordError?.let { message -> { Text(message) } },
            visualTransformation = if (state.passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { viewModel.signIn(onLogin) }),
            colors = fieldColors
        )
        Spacer(Modifier.height(8.dp))


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = state.rememberMe,
                onCheckedChange = viewModel::onRememberMeChanged,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "Remember Me",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clickable { viewModel.onRememberMeChanged(!state.rememberMe) }
                    .padding(start = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onForgotPassword) {
                Text("Forgot Password ?", color = colors.primary)
            }
        }

        Spacer(Modifier.height(8.dp))
        LabCareButton(
            onClick = { viewModel.signIn(onLogin) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = colors.onPrimary
                )
            } else {
                Text("Login")
            }
        }

        Spacer(Modifier.height(12.dp))
        OrDivider()

        Spacer(Modifier.height(12.dp))
        LabCareOutlinedButton(
            onClick = googleSignIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            GoogleGlyph()
            Spacer(Modifier.width(8.dp))
            Text("SignIn With Google")
        }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Don’t have account ? ", color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onSignup) {
                Text("Signup", color = colors.primary)
            }
        }
        }
    }
}

@Composable
fun SignupScreen(
    onVerify: () -> Unit,
    onLogin: () -> Unit,
    viewModel: SignupViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showTermsDialog by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val googleSignIn = rememberGoogleSignInLauncher(
        onIdToken = { viewModel.signInWithGoogleIdToken(it, onVerify) },
        onError = viewModel::showExternalSignInError
    )
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outline,
        focusedLabelColor = colors.primary,
        cursorColor = colors.primary
    )

    AuthSnackbarLayout(
        errorMessage = state.errorMessage,
        onErrorShown = viewModel::clearErrorMessage
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.surface)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onLogin) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to login",
                    tint = colors.onSurface
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Hello",
                color = colors.onSurface,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Create an account with your email and password",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            leadingIcon = {
                Icon(Icons.Outlined.Email, contentDescription = null, tint = colors.onSurfaceVariant)
            },
            singleLine = true,
            isError = state.emailError != null,
            supportingText = state.emailError?.let { message -> { Text(message) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            colors = fieldColors
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            leadingIcon = {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.onSurfaceVariant)
            },
            trailingIcon = {
                IconButton(onClick = viewModel::togglePasswordVisibility) {
                    Icon(
                        imageVector = if (state.passwordVisible) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = if (state.passwordVisible) "Hide password" else "Show password",
                        tint = colors.onSurfaceVariant
                    )
                }
            },
            singleLine = true,
            isError = state.passwordError != null,
            supportingText = state.passwordError?.let { message -> { Text(message) } },
            visualTransformation = if (state.passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            colors = fieldColors
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Confirm Password") },
            leadingIcon = {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.onSurfaceVariant)
            },
            singleLine = true,
            isError = state.confirmPasswordError != null,
            supportingText = state.confirmPasswordError?.let { message -> { Text(message) } },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { viewModel.createAccount(onVerify) }),
            colors = fieldColors
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = state.termsAccepted,
                onCheckedChange = viewModel::onTermsAcceptedChanged,
                modifier = Modifier.size(40.dp)
            )
            Text("I Agree to", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            TextButton(
                onClick = { showTermsDialog = true },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Text("Terms & Conditions", color = colors.primary)
            }
        }
        Spacer(Modifier.height(8.dp))
        LabCareButton(
            onClick = { viewModel.createAccount(onVerify) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = colors.onPrimary
                )
            } else {
                Text("Signup")
            }
        }

        Spacer(Modifier.height(12.dp))
        OrDivider()

        Spacer(Modifier.height(12.dp))
        LabCareOutlinedButton(
            onClick = googleSignIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            GoogleGlyph()
            Spacer(Modifier.width(8.dp))
            Text("Signup With Google")
        }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Already a user ? ", color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onLogin) {
                Text("Signin", color = colors.primary)
            }
        }
        }

        if (showTermsDialog) {
            TermsAndConditionsDialog(
                onDismiss = { showTermsDialog = false },
                onAccept = {
                    viewModel.onTermsAcceptedChanged(true)
                    showTermsDialog = false
                }
            )
        }
    }
}

@Composable
private fun TermsAndConditionsDialog(
    onDismiss: () -> Unit,
    onAccept: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Terms & Conditions",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Please read these terms before creating your LabCare account.",
                    style = MaterialTheme.typography.bodyMedium
                )
                TermsSection(
                    title = "1. LabCare services",
                    description = "LabCare helps you request diagnostic tests, arrange sample collection, and access reports from participating laboratories and service providers. Available tests, collection options, and timelines may vary by location."
                )
                TermsSection(
                    title = "2. Booking and sample collection",
                    description = "Provide accurate contact and booking details. Follow any preparation instructions provided for your test. A laboratory or collection provider may contact you to confirm availability, identity, or collection details."
                )
                TermsSection(
                    title = "3. Your consent and information",
                    description = "When you request a test, you authorize LabCare to use the information you submit to coordinate that request and share relevant details with the selected laboratory and collection provider so they can perform the requested service and return the report."
                )
                TermsSection(
                    title = "4. Test reports",
                    description = "Reports are produced by the laboratory performing the test. LabCare displays reports for your convenience but does not interpret them as a diagnosis. Discuss results with a qualified healthcare professional. LabCare is not an emergency service."
                )
                TermsSection(
                    title = "5. Account security",
                    description = "Keep your sign-in details private and use the app only for your own account. Contact LabCare if you believe someone has accessed your account without permission."
                )
                TermsSection(
                    title = "6. Availability and changes",
                    description = "Bookings and app features depend on the availability of participating providers and technical services. These terms may be updated as the app and its services change."
                )
                Text(
                    text = "By selecting “I Agree”, you confirm that you have read and accept these terms.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onAccept) {
                Text("I Agree")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun TermsSection(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(description, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun OrDivider() {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outlineVariant)
        Text("Or", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
        HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outlineVariant)
    }
}

@Composable
private fun GoogleGlyph() {
   Icon(
       painter = painterResource(R.drawable.ic_google),
       contentDescription = "Google",
       tint = Color.Unspecified,

       modifier = Modifier.size(24.dp)
   )
}


@Composable
fun VerifyScreen(onComplete: () -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Verification screen")
        LabCareButton(onClick = onComplete) { Text("Continue to home") }
    }
}
