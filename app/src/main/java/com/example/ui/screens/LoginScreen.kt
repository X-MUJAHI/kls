package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.ui.components.rememberKlsLogoPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UserRole
import com.example.ui.theme.KlsBorder
import com.example.ui.theme.KlsCardWhite
import com.example.ui.theme.KlsCrimson
import com.example.ui.theme.KlsCrimsonTint
import com.example.ui.theme.KlsInk
import com.example.ui.theme.KlsMuted
import com.example.ui.theme.KlsNavy
import com.example.ui.theme.KlsNavyTint
import com.example.ui.theme.KlsSlateBg
import com.example.ui.theme.KlsSolarOrange
import com.example.ui.theme.KlsSolarTint

@Composable
fun LoginScreen(
    isBusy: Boolean,
    authMessage: String?,
    onQuickSignIn: (UserRole) -> Unit,
    onGoogleAccountSignIn: (email: String, displayName: String) -> Unit,
    onEmailSignIn: (email: String, password: String) -> Unit,
    onEmailSignUp: (displayName: String, email: String, password: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onDismissMessage: () -> Unit
) {
    var showEmailPanel by remember { mutableStateOf(false) }
    var isSignUpMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showGoogleDialog by remember { mutableStateOf(false) }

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
                .widthIn(max = 460.dp)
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
                            .height(92.dp)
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
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Solar Hardware Inventory, Stock Allocation & Lead Pipeline",
                        style = MaterialTheme.typography.bodySmall,
                        color = KlsMuted,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(18.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = KlsSolarTint,
                        border = BorderStroke(1.dp, KlsSolarOrange.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Local On-Device Workspace Mode — All inventory, leads & roles persist locally in Room SQLite.",
                            style = MaterialTheme.typography.bodySmall,
                            color = KlsInk,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    if (!authMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KlsCrimsonTint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = authMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KlsCrimson,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onDismissMessage) {
                                    Text("OK", color = KlsCrimson)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Primary Google Identity Sign-In
                    Button(
                        onClick = { showGoogleDialog = true },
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

                    Spacer(Modifier.height(10.dp))

                    // Quick Role Access Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onQuickSignIn(UserRole.ADMIN) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, KlsNavy.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_admin_login_button")
                        ) {
                            Icon(
                                Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = KlsNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Admin", color = KlsNavy, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onQuickSignIn(UserRole.WORKER) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, KlsBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_worker_login_button")
                        ) {
                            Icon(
                                Icons.Default.Badge,
                                contentDescription = null,
                                tint = KlsInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Worker", color = KlsInk, maxLines = 1)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = KlsBorder)
                    Spacer(Modifier.height(8.dp))

                    TextButton(
                        onClick = { showEmailPanel = !showEmailPanel },
                        modifier = Modifier.testTag("toggle_email_auth_button")
                    ) {
                        Text(
                            text = if (showEmailPanel) "Hide Email & Password Form" else "Sign in with Email & Password",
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
                            label = { Text("Work Email") },
                            placeholder = { Text("name@klspowersolar.com") },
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
                            Text(if (isSignUpMode) "Create Team Account" else "Sign In")
                        }
                    }
                }
            }
        }
    }

    if (showGoogleDialog) {
        var googleEmail by remember { mutableStateOf("klspowersolar@klspowersolar.com") }
        var googleName by remember { mutableStateOf("KLS Operations Admin") }
        AlertDialog(
            onDismissRequest = { showGoogleDialog = false },
            title = { Text("Choose Google Account") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Select a preset KLS identity or enter an email to sign in locally (`klspowersolar@klspowersolar.com` grants Admin; other emails default to Worker).",
                        style = MaterialTheme.typography.bodySmall,
                        color = KlsMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = {
                                googleEmail = "klspowersolar@klspowersolar.com"
                                googleName = "KLS Operations Admin"
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = KlsNavyTint,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "KLS Admin",
                                style = MaterialTheme.typography.labelMedium,
                                color = KlsNavy,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Surface(
                            onClick = {
                                googleEmail = "field.rep@klspowersolar.com"
                                googleName = "Arjun Field Rep"
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = KlsCardWhite,
                            border = BorderStroke(1.dp, KlsBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Field Worker",
                                style = MaterialTheme.typography.labelMedium,
                                color = KlsInk,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = googleName,
                        onValueChange = { googleName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = googleEmail,
                        onValueChange = { googleEmail = it },
                        label = { Text("Google Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGoogleDialog = false
                        onGoogleAccountSignIn(googleEmail, googleName)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KlsNavy)
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoogleDialog = false }) { Text("Cancel") }
            }
        )
    }
}
