package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.components.rememberKlsLogoPainter
import com.example.ui.theme.KlsBorder
import com.example.ui.theme.KlsCrimson
import com.example.ui.theme.KlsCrimsonTint
import com.example.ui.theme.KlsForestGreen
import com.example.ui.theme.KlsForestTint
import com.example.ui.theme.KlsMuted
import com.example.ui.theme.KlsNavy
import com.example.ui.theme.KlsSlateBg
import com.example.ui.theme.KlsSolarOrange
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    isBusy: Boolean,
    authMessage: String?,
    isInfoMessage: Boolean,
    onSetBusy: (Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    onGoogleIdToken: (String) -> Unit,
    onEmailSignIn: (email: String, password: String) -> Unit,
    onEmailSignUp: (displayName: String, email: String, password: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onDismissMessage: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showEmailPanel by remember { mutableStateOf(false) }
    var isSignUpMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }

    // Silent One-Tap check for previously authorized Google accounts
    LaunchedEffect(Unit) {
        val activity = context.findActivity() ?: return@LaunchedEffect
        val clientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
            ?: return@LaunchedEffect
        if (clientId.isBlank()) return@LaunchedEffect

        autoSignInJob = scope.launch {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            try {
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    onGoogleIdToken(token)
                }
            } catch (_: Exception) {
                // Silent check; user can sign in interactively below
            }
        }
    }

    fun launchInteractiveGoogleSignIn() {
        val activity = context.findActivity()
        if (activity == null) {
            onAuthError("Unable to start Google Sign-In from current screen")
            return
        }
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            ""
        }
        if (clientId.isBlank()) {
            onAuthError("Google Sign-In is not configured (missing default_web_client_id)")
            return
        }

        autoSignInJob?.cancel()
        onDismissMessage()
        onSetBusy(true)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        scope.launch {
            try {
                val result = credentialManager.getCredential(activity, request)
                val cred = result.credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    onGoogleIdToken(token)
                } else {
                    onSetBusy(false)
                    onAuthError("Unsupported Google credential returned")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
                onSetBusy(false)
                val msg = e.errorMessage?.toString().orEmpty().ifBlank { e.message.orEmpty() }
                val looksLikeUserCancel = msg.isBlank() ||
                    msg.contains("activity is cancelled by the user", ignoreCase = true) ||
                    msg.contains("user cancel", ignoreCase = true)
                if (!looksLikeUserCancel) {
                    onAuthError("Google Sign-In failed ($msg). Check SHA-1 in Firebase Console.")
                }
            } catch (e: NoCredentialException) {
                Log.w("Auth", "No Google credentials available: ${e.message}", e)
                onSetBusy(false)
                onAuthError("No Google account available or app SHA-1 is not registered in Firebase Console.")
            } catch (e: GetCredentialException) {
                Log.e("Auth", "Google Sign-In credential error: ${e.type} - ${e.errorMessage}", e)
                onSetBusy(false)
                onAuthError(e.errorMessage?.toString() ?: e.localizedMessage ?: "Google Sign-In failed")
            } catch (e: CancellationException) {
                onSetBusy(false)
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Google Sign-In failed", e)
                onSetBusy(false)
                onAuthError(e.localizedMessage ?: "Google Sign-In failed")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KlsSlateBg)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, KlsBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = rememberKlsLogoPainter(),
                        contentDescription = stringResource(id = R.string.cd_kls_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(88.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = KlsNavy
                    )
                    Text(
                        text = stringResource(id = R.string.company_full_name),
                        style = MaterialTheme.typography.labelMedium,
                        color = KlsMuted,
                        textAlign = TextAlign.Center
                    )

                    if (!authMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(14.dp))
                        val bg = if (isInfoMessage) KlsForestTint else KlsCrimsonTint
                        val fg = if (isInfoMessage) KlsForestGreen else KlsCrimson
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = authMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = fg,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onDismissMessage) {
                                    Text("OK", color = fg)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = { launchInteractiveGoogleSignIn() },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = KlsNavy),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Continue with Google")
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = KlsBorder)
                    Spacer(Modifier.height(6.dp))

                    TextButton(
                        onClick = { showEmailPanel = !showEmailPanel },
                        modifier = Modifier.testTag("toggle_email_auth_button")
                    ) {
                        Text(
                            text = if (showEmailPanel) "Hide Email Sign In" else "Sign in with Email",
                            color = KlsNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (showEmailPanel) {
                        Spacer(Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = !isSignUpMode,
                                onClick = { isSignUpMode = false },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                            ) {
                                Text("Sign In")
                            }
                            SegmentedButton(
                                selected = isSignUpMode,
                                onClick = { isSignUpMode = true },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                            ) {
                                Text("Sign Up")
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        if (isSignUpMode) {
                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                label = { Text("Full Name") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_name_input")
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_email_input")
                        )

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )

                        if (!isSignUpMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { onForgotPassword(email) }) {
                                    Text("Forgot Password?", color = KlsMuted)
                                }
                            }
                        } else {
                            Spacer(Modifier.height(12.dp))
                        }

                        Button(
                            onClick = {
                                if (isSignUpMode) {
                                    onEmailSignUp(displayName, email, password)
                                } else {
                                    onEmailSignIn(email, password)
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = KlsSolarOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("email_auth_submit_button")
                        ) {
                            Text(if (isSignUpMode) "Create Account" else "Sign In")
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
