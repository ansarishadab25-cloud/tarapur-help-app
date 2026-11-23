package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.auth.registerWithEmailPassword
import com.example.auth.sendPasswordReset
import com.example.auth.signInWithEmailPassword
import com.example.data.TarapurConstants
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginRegisterModal(
    reasonSubtitle: String? = null,
    adminOnlyMode: Boolean = false,
    onDismiss: () -> Unit,
    onAuthSuccess: (FirebaseUser?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val colors = LocalTarapurColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 0 = Login, 1 = Naya Account (Sign Up / Register)
    var selectedTab by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    // Login inputs
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }

    // Registration inputs
    var fullName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var selectedWard by remember { mutableStateOf(TarapurConstants.AREAS.first()) }
    var registerEmail by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }
    var showRegisterPassword by remember { mutableStateOf(false) }
    val modalScrollState = rememberScrollState()

    LaunchedEffect(errorMessage, infoMessage) {
        if (errorMessage != null || infoMessage != null) {
            modalScrollState.animateScrollTo(0)
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isLoading) onDismiss() },
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(modalScrollState)
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (adminOnlyMode) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DeepForestGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Admin Login",
                                tint = BrightLimeGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                    }
                    Column {
                        Text(
                            text = if (adminOnlyMode) "Admin Login" else "Tarapur Help & Seva",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = reasonSubtitle ?: if (adminOnlyMode) {
                                "Sirf authorized Admin Gmail se sign in karein"
                            } else {
                                "Task post karne, help dene ya profile save karne ke liye login karein"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }
                IconButton(
                    onClick = { if (!isLoading) onDismiss() },
                    modifier = Modifier.testTag("auth_modal_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close login modal",
                        tint = colors.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 2-Tab Switch for regular users ("Login" / "Naya Account")
            if (!adminOnlyMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.subtleSurface)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AuthTabPill(
                        label = "Login",
                        selected = selectedTab == 0,
                        testTag = "auth_tab_login",
                        onClick = {
                            selectedTab = 0
                            errorMessage = null
                            infoMessage = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AuthTabPill(
                        label = "Naya Account",
                        selected = selectedTab == 1,
                        testTag = "auth_tab_signup",
                        onClick = {
                            selectedTab = 1
                            errorMessage = null
                            infoMessage = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            if (errorMessage != null) {
                Surface(
                    color = colors.errorBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.errorFg.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.errorFg,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (infoMessage != null) {
                Surface(
                    color = colors.successBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.successFg.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = infoMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.successFg,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (adminOnlyMode || selectedTab == 0) {
                // LOGIN TAB
                OutlinedTextField(
                    value = loginEmail,
                    onValueChange = { loginEmail = it; errorMessage = null; infoMessage = null },
                    label = { Text(if (adminOnlyMode) "Admin Email" else "Email Address") },
                    placeholder = { Text("example@gmail.com") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = colors.headingAccent) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_login_email_input")
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = loginPassword,
                    onValueChange = { loginPassword = it; errorMessage = null },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = colors.headingAccent) },
                    trailingIcon = {
                        IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                            Icon(
                                imageVector = if (showLoginPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password visibility",
                                tint = colors.inkSecondary
                            )
                        }
                    },
                    visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_login_password_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            if (isLoading) return@TextButton
                            errorMessage = null
                            infoMessage = null
                            isLoading = true
                            sendPasswordReset(
                                email = loginEmail,
                                scope = scope,
                                onSuccess = { msg ->
                                    isLoading = false
                                    infoMessage = msg
                                },
                                onError = { err ->
                                    isLoading = false
                                    errorMessage = err
                                }
                            )
                        },
                        modifier = Modifier.testTag("auth_forgot_password_button")
                    ) {
                        Text(
                            text = "Forgot Password?",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.headingAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isLoading) return@Button
                        errorMessage = null
                        infoMessage = null
                        isLoading = true
                        signInWithEmailPassword(
                            email = loginEmail,
                            password = loginPassword,
                            scope = scope,
                            onAuthSuccess = { user ->
                                isLoading = false
                                onAuthSuccess(user)
                            },
                            onAuthError = { err ->
                                isLoading = false
                                errorMessage = err
                            }
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("auth_login_submit_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = colors.primaryActionFg, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = if (adminOnlyMode) "Login as Admin" else "Login Karein",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // SIGN UP / REGISTRATION TAB
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { if (it.length <= 80) fullName = it; errorMessage = null },
                    label = { Text("Full Name (Poora Naam)") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = colors.headingAccent) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_signup_name_input")
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it.filter { c -> c.isDigit() }.take(12); errorMessage = null },
                    label = { Text("Mobile / WhatsApp Number") },
                    prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold, color = colors.headingAccent) },
                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = colors.headingAccent) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_signup_phone_input")
                )

                Spacer(Modifier.height(10.dp))

                WardDropdownField(
                    selectedWard = selectedWard,
                    onSelectWard = { selectedWard = it },
                    label = "Ward / Area (17 Tarapur Wards / Rural)",
                    testTag = "auth_signup_ward_dropdown"
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = registerEmail,
                    onValueChange = { registerEmail = it; errorMessage = null },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = colors.headingAccent) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_signup_email_input")
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = registerPassword,
                    onValueChange = { registerPassword = it; errorMessage = null },
                    label = { Text("Create Password (min 6 chars)") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = colors.headingAccent) },
                    trailingIcon = {
                        IconButton(onClick = { showRegisterPassword = !showRegisterPassword }) {
                            Icon(
                                imageVector = if (showRegisterPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password visibility",
                                tint = colors.inkSecondary
                            )
                        }
                    },
                    visualTransformation = if (showRegisterPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_signup_password_input")
                )

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (isLoading) return@Button
                        errorMessage = null
                        infoMessage = null
                        isLoading = true
                        registerWithEmailPassword(
                            context = context,
                            fullName = fullName,
                            mobileNumber = mobileNumber,
                            wardArea = selectedWard,
                            email = registerEmail,
                            password = registerPassword,
                            scope = scope,
                            onAuthSuccess = { user ->
                                isLoading = false
                                onAuthSuccess(user)
                            },
                            onAuthError = { err ->
                                isLoading = false
                                errorMessage = err
                            }
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryActionBg,
                        contentColor = colors.primaryActionFg
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("auth_signup_submit_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = colors.primaryActionFg, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = "Naya Account Banayein",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = colors.cardBorder)
                Text(
                    text = "  YA PHIR (SOCIAL LOGIN)  ",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkTertiary,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = colors.cardBorder)
            }

            Spacer(Modifier.height(12.dp))

            // Continue with Google (Official CredentialManager + GoogleAuthProvider)
            Button(
                onClick = {
                    if (isLoading) return@Button
                    errorMessage = null
                    infoMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = { user ->
                            isLoading = false
                            onAuthSuccess(user)
                        },
                        onAuthError = { err ->
                            isLoading = false
                            errorMessage = err
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightLimeGreen,
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_google_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(DeepForestGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightLimeGreen,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Continue with Google",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepForestGreen
                )
            }

            if (!adminOnlyMode) {
                Spacer(Modifier.height(10.dp))

                // Continue with Facebook (Safe non-crashing setup notice)
                OutlinedButton(
                    onClick = {
                        errorMessage = null
                        infoMessage = "Facebook login abhi setup ho raha hai — kripya Google ya Email se login karein."
                    },
                    enabled = !isLoading,
                    border = BorderStroke(1.dp, Color(0xFF1877F2).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("auth_facebook_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1877F2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "f",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Continue with Facebook",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Bottom Guest Mode Dismiss Button
                TextButton(
                    onClick = { if (!isLoading) onDismiss() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auth_continue_guest_button")
                ) {
                    Text(
                        text = "Bina Login ke Aage Badhein (Guest Mode)",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun AuthTabPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primaryActionBg else colors.subtleSurface)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.primaryActionFg else colors.inkPrimary
        )
    }
}
