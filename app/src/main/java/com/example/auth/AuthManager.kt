package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.TarapurConstants
import com.example.data.TarapurRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "AuthManager"

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun isAdminUser(user: FirebaseUser?): Boolean {
    if (user == null || !user.isEmailVerified) return false
    val email = user.email?.trim() ?: return false
    return email.equals(TarapurConstants.ADMIN_EMAIL, ignoreCase = true)
}

/**
 * Validates that `R.string.default_web_client_id` is a real OAuth Web Client ID
 * (and not a CI fallback placeholder or blank string).
 */
internal fun isValidGoogleWebClientId(rawClientId: String?): Boolean {
    val clientId = rawClientId?.trim().orEmpty()
    if (clientId.isBlank()) return false
    val isPlaceholder = clientId.equals("default_web_client_id", ignoreCase = true) ||
        clientId.contains("placeholder", ignoreCase = true) ||
        clientId.contains("your_", ignoreCase = true) ||
        clientId.contains("example", ignoreCase = true) ||
        clientId.startsWith("TODO", ignoreCase = true) ||
        !clientId.endsWith(".apps.googleusercontent.com")
    return !isPlaceholder
}

/**
 * Resolves `R.string.default_web_client_id` directly from generated Google Services resources.
 */
private fun resolveValidWebClientId(context: Context): String? {
    return try {
        val clientId = context.getString(R.string.default_web_client_id).trim()
        if (isValidGoogleWebClientId(clientId)) clientId else null
    } catch (_: Exception) {
        null
    }
}

fun mapFirebaseAuthError(error: Throwable): String {
    val code = (error as? FirebaseAuthException)?.errorCode
    return when (code) {
        "ERROR_OPERATION_NOT_ALLOWED" ->
            "Email/Password login abhi Firebase Console me chalu nahi hai — kripya 'Continue with Google' use karein ya Admin Console me Email/Password enable karein."
        "ERROR_EMAIL_ALREADY_IN_USE" ->
            "Yeh email pehle se registered hai. Kripya Login tab se sign in karein."
        "ERROR_INVALID_EMAIL" ->
            "Kripya sahi email address darj karein."
        "ERROR_WEAK_PASSWORD" ->
            "Password kam se kam 6 characters ka hona chahiye."
        "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" ->
            "Email ya Password galat hai. Kripya dubara check karein."
        "ERROR_USER_NOT_FOUND" ->
            "Is email se koi account nahi mila. Naya Account banayein."
        "ERROR_NETWORK_REQUEST_FAILED" ->
            "Internet connection nahi hai. Network check karke dubara try karein."
        "ERROR_TOO_MANY_REQUESTS" ->
            "Bahut zyada koshishein ho gayi hain. Thodi der baad try karein."
        else -> error.localizedMessage ?: "Authentication fail ho gayi. Kripya dubara try karein."
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = resolveValidWebClientId(context)
    if (clientId == null) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val activity = context.findActivity() ?: run {
                onUnauthenticated()
                return@launch
            }
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (FirebaseUser?) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = resolveValidWebClientId(context)
    if (clientId == null) {
        val rawId = runCatching { context.getString(R.string.default_web_client_id).trim() }.getOrDefault("")
        val projectId = runCatching { com.google.firebase.FirebaseApp.getInstance().options.projectId }.getOrNull().orEmpty()
        val diagTag = when {
            rawId.isBlank() -> "missing"
            rawId.contains("placeholder", ignoreCase = true) -> "placeholder"
            else -> "invalid"
        }
        Log.w(TAG, "Google Sign-In aborted: default_web_client_id=$diagTag, projectId=$projectId")
        onAuthError(
            "Is APK me real Firebase google-services.json nahi hai ($diagTag${if (projectId.isNotBlank()) ", project=$projectId" else ""}). " +
                "AI Studio ke Settings menu se APK download karein, ya GitHub Repo -> Settings -> Secrets -> Actions me GOOGLE_SERVICES_JSON aur DEBUG_KEYSTORE_BASE64 add karke rebuild karein."
        )
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Google Sign-In start nahi ho saka (invalid activity context). Kripya Email & Password se login karein.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = try {
                credentialManager.getCredential(activity, primaryRequest).credential
            } catch (_: NoCredentialException) {
                // Separate single-option request listing all Gmail accounts on the device
                val fallbackGoogleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackGoogleIdOption)
                    .build()
                credentialManager.getCredential(activity, fallbackRequest).credential
            }
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val user = withContext(NonCancellable) {
                    val authResult = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    authResult.user ?: Firebase.auth.currentUser
                }
                withContext(NonCancellable + Dispatchers.Main.immediate) {
                    onAuthSuccess(user)
                }
            } else {
                onAuthError(
                    "Google Sign-In credential invalid mila — kripya dubara try karein ya 'Naya Account' se login karein."
                )
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
            onAuthError(
                "Google Sign-In cancel hua (agar account choose karne par cancel ho raha hai to is APK ke signing SHA-1 ko Firebase Console me add karna hoga)."
            )
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential available: ${e.message}", e)
            onAuthError(
                "Phone me koi Gmail / Google account sign-in ke liye nahi mila. Device Settings me Gmail account add karke dubara try karein."
            )
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Google Credential Manager failed: ${e.type} - ${e.message}", e)
            onAuthError(
                "Google Sign-In fail hua (${e.localizedMessage ?: e.type}). Kripya Play Services & internet check karke dubara try karein."
            )
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            val detail = mapFirebaseAuthError(e)
            onAuthError("Google Sign-In error: $detail")
        }
    }
}

fun signInWithEmailPassword(
    email: String,
    password: String,
    scope: CoroutineScope,
    onAuthSuccess: (FirebaseUser?) -> Unit,
    onAuthError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
        onAuthError("Kripya sahi email address darj karein.")
        return
    }
    if (password.length < 6) {
        onAuthError("Password kam se kam 6 characters ka hona chahiye.")
        return
    }
    scope.launch {
        try {
            val user = withContext(NonCancellable) {
                val result = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
                result.user ?: Firebase.auth.currentUser
            }
            withContext(NonCancellable + Dispatchers.Main.immediate) {
                onAuthSuccess(user)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Email sign-in failed", e)
            onAuthError(mapFirebaseAuthError(e))
        }
    }
}

fun registerWithEmailPassword(
    context: Context,
    fullName: String,
    mobileNumber: String,
    wardArea: String,
    email: String,
    password: String,
    scope: CoroutineScope,
    onAuthSuccess: (FirebaseUser?) -> Unit,
    onAuthError: (String) -> Unit
) {
    val cleanName = fullName.trim()
    val cleanDigits = mobileNumber.filter { it.isDigit() }
    val cleanEmail = email.trim()
    when {
        cleanName.length < 2 -> {
            onAuthError("Kripya apna poora naam likhein.")
            return
        }
        cleanDigits.length < 10 -> {
            onAuthError("Kripya sahi 10-digit WhatsApp / Mobile number darj karein.")
            return
        }
        cleanEmail.isBlank() || !cleanEmail.contains("@") -> {
            onAuthError("Kripya sahi email address darj karein.")
            return
        }
        password.length < 6 -> {
            onAuthError("Password kam se kam 6 characters ka rakhein.")
            return
        }
    }
    val appContext = context.applicationContext ?: context
    scope.launch {
        try {
            // Run account creation + profile sync inside NonCancellable so AuthStateListener
            // recomposition cannot cancel profile creation or onAuthSuccess mid-flight.
            val user = withContext(NonCancellable) {
                val authResult = Firebase.auth
                    .createUserWithEmailAndPassword(cleanEmail, password)
                    .await()
                val createdUser = authResult.user ?: Firebase.auth.currentUser
                if (createdUser != null) {
                    try {
                        createdUser.updateProfile(
                            userProfileChangeRequest { displayName = cleanName }
                        ).await()
                    } catch (profileErr: Exception) {
                        Log.w(TAG, "Failed updating Auth displayName: ${profileErr.message}")
                    }
                    try {
                        val repo = TarapurRepository(appContext)
                        repo.ensureUserProfileExists(
                            userId = createdUser.uid,
                            displayName = cleanName,
                            email = cleanEmail,
                            preferredArea = wardArea,
                            whatsappNumber = cleanDigits,
                            forceUpdateBasics = true
                        )
                    } catch (repoErr: Exception) {
                        Log.w(TAG, "Deferred Firestore profile sync after registration: ${repoErr.message}")
                    }
                }
                createdUser
            }
            withContext(NonCancellable + Dispatchers.Main.immediate) {
                onAuthSuccess(user)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Email registration failed", e)
            onAuthError(mapFirebaseAuthError(e))
        }
    }
}

fun sendPasswordReset(
    email: String,
    scope: CoroutineScope,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
        onError("Password reset ke liye pehle apna email address darj karein.")
        return
    }
    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            onSuccess("Password reset link $cleanEmail par bhej diya gaya hai. Inbox/Spam check karein.")
        } catch (e: Exception) {
            Log.e(TAG, "Password reset failed", e)
            onError(mapFirebaseAuthError(e))
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
