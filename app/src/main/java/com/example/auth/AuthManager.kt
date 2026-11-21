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
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun isAdminUser(user: FirebaseUser?): Boolean {
    val email = user?.email?.trim() ?: return false
    return email.equals(TarapurConstants.ADMIN_EMAIL, ignoreCase = true)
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
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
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
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Unable to start sign-in from current context")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .await()
                onAuthSuccess(authResult.user ?: Firebase.auth.currentUser)
            } else {
                onAuthError("Unexpected credential type received")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In fail ho gaya. Dubara try karein.")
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
            val result = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            onAuthSuccess(result.user ?: Firebase.auth.currentUser)
        } catch (e: Exception) {
            Log.e("Auth", "Email sign-in failed", e)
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
    scope.launch {
        try {
            val authResult = Firebase.auth
                .createUserWithEmailAndPassword(cleanEmail, password)
                .await()
            val user = authResult.user ?: Firebase.auth.currentUser
            if (user != null) {
                try {
                    user.updateProfile(
                        userProfileChangeRequest { displayName = cleanName }
                    ).await()
                } catch (profileErr: Exception) {
                    Log.w("Auth", "Failed updating Auth displayName: ${profileErr.message}")
                }
                val repo = TarapurRepository(context)
                repo.ensureUserProfileExists(
                    userId = user.uid,
                    displayName = cleanName,
                    email = cleanEmail,
                    preferredArea = wardArea,
                    whatsappNumber = cleanDigits,
                    forceUpdateBasics = true
                )
            }
            onAuthSuccess(user)
        } catch (e: Exception) {
            Log.e("Auth", "Email registration failed", e)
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
            Log.e("Auth", "Password reset failed", e)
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
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
