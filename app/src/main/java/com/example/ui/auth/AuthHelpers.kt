package com.example.ui.auth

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
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

sealed interface SignInResult {
    data object Success : SignInResult
    data object Cancelled : SignInResult
    data class Error(val message: String) : SignInResult
}

suspend fun attemptSilentGoogleSignIn(context: Context): Boolean {
    if (Firebase.auth.currentUser != null) return true
    val activity = context.findActivity() ?: return false
    val webClientId = runCatching { context.getString(R.string.default_web_client_id) }
        .getOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: return false

    return try {
        val credentialManager = CredentialManager.create(activity)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(
            request = request,
            context = activity
        )
        exchangeCredentialForFirebaseAuth(result.credential) is SignInResult.Success
    } catch (e: CancellationException) {
        throw e
    } catch (_: NoCredentialException) {
        false
    } catch (_: GetCredentialCancellationException) {
        false
    } catch (e: Exception) {
        Log.w("Auth", "Silent sign-in skipped: ${e.message}")
        false
    }
}

suspend fun signInWithGoogleInteractive(context: Context): SignInResult {
    val activity = context.findActivity()
        ?: return SignInResult.Error("Unable to open sign-in from this screen context.")
    val webClientId = runCatching { context.getString(R.string.default_web_client_id) }
        .getOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: return SignInResult.Error("Google Sign-In is not configured yet. Please try again after setup.")

    return try {
        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        val result = credentialManager.getCredential(
            request = request,
            context = activity
        )
        exchangeCredentialForFirebaseAuth(result.credential)
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "User cancelled Google Sign-In: ${e.message}")
        SignInResult.Cancelled
    } catch (e: GetCredentialException) {
        Log.e("Auth", "Credential Manager error: ${e.message}", e)
        SignInResult.Error("Google Sign-In failed. Check your connection and Google account.")
    } catch (e: Exception) {
        Log.e("Auth", "Unexpected Google Sign-In error: ${e.message}", e)
        SignInResult.Error(e.localizedMessage ?: "Sign-in failed. Please try again.")
    }
}

private suspend fun exchangeCredentialForFirebaseAuth(
    credential: androidx.credentials.Credential
): SignInResult {
    if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleToken.idToken, null)
        Firebase.auth.signInWithCredential(firebaseCredential).await()
        return SignInResult.Success
    }
    return SignInResult.Error("Unsupported credential type returned by Google.")
}

suspend fun signOutCompletely(context: Context) {
    withContext(NonCancellable) {
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }.onFailure { err ->
            Log.w("Auth", "Credential state clear warning: ${err.message}")
        }
        Firebase.auth.signOut()
    }
}
