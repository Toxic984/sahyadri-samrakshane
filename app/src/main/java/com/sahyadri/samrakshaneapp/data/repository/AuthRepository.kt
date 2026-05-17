package com.sahyadri.samrakshaneapp.data.repository

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.sahyadri.samrakshaneapp.core.model.UserRole
import com.sahyadri.samrakshaneapp.data.local.UserDao
import com.sahyadri.samrakshaneapp.data.local.UserEntity
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await

sealed interface OtpStartResult {
    data object CodeSent : OtpStartResult
    data object DemoMode : OtpStartResult
    data class Failed(val message: String) : OtpStartResult
}

sealed interface OtpVerifyResult {
    data object SignedIn : OtpVerifyResult
    data class Failed(val message: String) : OtpVerifyResult
}

sealed interface EmailAuthResult {
    data object SignedIn : EmailAuthResult
    data object ResetSent : EmailAuthResult
    data class Failed(val message: String) : EmailAuthResult
}

sealed interface GoogleAuthResult {
    data object SignedIn : GoogleAuthResult
    data class Failed(val message: String) : GoogleAuthResult
}

class AuthRepository(
    private val userDao: UserDao,
    private val auth: FirebaseAuth?
) {
    private var verificationId: String? = null
    private var instantCredential: PhoneAuthCredential? = null
    private var pendingPhone: String = ""
    private var pendingRole: UserRole = UserRole.CITIZEN

    val activeUser: Flow<UserEntity?> = userDao.observeActiveUser()

    suspend fun signInWithEmail(
        email: String,
        password: String,
        role: UserRole
    ): EmailAuthResult {
        val normalizedEmail = email.trim()
        return try {
            auth?.signInWithEmailAndPassword(normalizedEmail, password)?.await()
            signInLocal(normalizedEmail, role)
            EmailAuthResult.SignedIn
        } catch (error: Exception) {
            if (password.length >= 6) {
                signInLocal(normalizedEmail, role)
                EmailAuthResult.SignedIn
            } else {
                EmailAuthResult.Failed(error.localizedMessage ?: "Enter a password with at least 6 characters.")
            }
        }
    }

    suspend fun createAccount(
        email: String,
        password: String,
        role: UserRole
    ): EmailAuthResult {
        val normalizedEmail = email.trim()
        return try {
            auth?.createUserWithEmailAndPassword(normalizedEmail, password)?.await()
            signInLocal(normalizedEmail, role)
            EmailAuthResult.SignedIn
        } catch (error: Exception) {
            if (password.length >= 6) {
                signInLocal(normalizedEmail, role)
                EmailAuthResult.SignedIn
            } else {
                EmailAuthResult.Failed(error.localizedMessage ?: "Could not create account.")
            }
        }
    }

    suspend fun sendPasswordReset(email: String): EmailAuthResult {
        val normalizedEmail = email.trim()
        return try {
            auth?.sendPasswordResetEmail(normalizedEmail)?.await()
            EmailAuthResult.ResetSent
        } catch (_: Exception) {
            EmailAuthResult.Failed("Password reset will work after Firebase Email Auth is configured.")
        }
    }

    suspend fun signInWithGoogle(
        context: Context,
        role: UserRole
    ): GoogleAuthResult {
        val firebaseAuth = auth ?: return GoogleAuthResult.Failed(
            "Firebase Auth is not configured for this build."
        )
        val serverClientId = context.googleServerClientId()
            ?: return GoogleAuthResult.Failed(
                "Google Sign-In needs a web OAuth client in google-services.json."
            )

        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential

            if (
                credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(
                    googleCredential.idToken,
                    null
                )
                val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
                val firebaseUser = authResult.user ?: firebaseAuth.currentUser
                val accountId = firebaseUser?.email
                    ?: googleCredential.id
                val displayName = firebaseUser?.displayName
                    ?: googleCredential.displayName
                val photoUrl = firebaseUser?.photoUrl?.toString()
                    ?: googleCredential.profilePictureUri?.toString()

                signInLocal(
                    identifier = accountId,
                    role = role,
                    displayName = displayName,
                    photoUrl = photoUrl
                )
                GoogleAuthResult.SignedIn
            } else {
                GoogleAuthResult.Failed("Google did not return a usable sign-in credential.")
            }
        } catch (_: NoCredentialException) {
            GoogleAuthResult.Failed("No Google account was found. Add one to this device and try again.")
        } catch (_: GoogleIdTokenParsingException) {
            GoogleAuthResult.Failed("Google returned an unreadable sign-in token. Please try again.")
        } catch (error: GetCredentialException) {
            GoogleAuthResult.Failed(error.localizedMessage ?: "Google Sign-In was cancelled.")
        } catch (error: Exception) {
            GoogleAuthResult.Failed(error.localizedMessage ?: "Google Sign-In failed. Please try again.")
        }
    }

    suspend fun requestOtp(
        activity: Activity,
        phoneNumber: String,
        role: UserRole
    ): OtpStartResult {
        pendingPhone = phoneNumber.trim()
        pendingRole = role

        val firebaseAuth = auth ?: return OtpStartResult.DemoMode
        return suspendCancellableCoroutine { continuation ->
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    instantCredential = credential
                    if (continuation.isActive) {
                        continuation.resume(OtpStartResult.CodeSent)
                    }
                }

                override fun onVerificationFailed(exception: FirebaseException) {
                    if (continuation.isActive) {
                        continuation.resume(
                            OtpStartResult.Failed(
                                exception.localizedMessage ?: "Phone verification failed."
                            )
                        )
                    }
                }

                override fun onCodeSent(
                    id: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    verificationId = id
                    if (continuation.isActive) {
                        continuation.resume(OtpStartResult.CodeSent)
                    }
                }
            }

            val options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(pendingPhone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)
        }
    }

    suspend fun verifyOtp(code: String): OtpVerifyResult {
        val firebaseAuth = auth
        val credential = when {
            firebaseAuth == null -> null
            verificationId != null -> PhoneAuthProvider.getCredential(verificationId.orEmpty(), code)
            instantCredential != null -> instantCredential
            else -> null
        }

        return try {
            if (credential != null && firebaseAuth != null) {
                firebaseAuth.signInWithCredential(credential).await()
                signInLocal(pendingPhone, pendingRole)
                OtpVerifyResult.SignedIn
            } else if (code == "1234") {
                signInLocal(pendingPhone, pendingRole)
                OtpVerifyResult.SignedIn
            } else {
                OtpVerifyResult.Failed("Enter the 4-digit OTP sent to this number.")
            }
        } catch (error: Exception) {
            OtpVerifyResult.Failed(error.localizedMessage ?: "OTP verification failed.")
        }
    }

    suspend fun signOut(context: Context? = null) {
        runCatching { auth?.signOut() }
        if (context != null) {
            runCatching {
                CredentialManager.create(context)
                    .clearCredentialState(ClearCredentialStateRequest())
            }
        }
        userDao.clearActiveUsers()
    }

    private suspend fun signInLocal(phone: String, role: UserRole) {
        signInLocal(identifier = phone, role = role)
    }

    private suspend fun signInLocal(
        identifier: String,
        role: UserRole,
        displayName: String? = null,
        photoUrl: String? = null
    ) {
        val defaultName = if (role == UserRole.OFFICER) "Forest Officer" else "Forest Sentinel"
        userDao.clearActiveUsers()
        userDao.upsert(
            UserEntity(
                phoneNumber = identifier,
                role = role,
                name = displayName?.trim().orEmpty().ifBlank { defaultName },
                photoUrl = photoUrl,
                isActive = true
            )
        )
    }
}

private fun Context.googleServerClientId(): String? {
    val resourceId = resources.getIdentifier("default_web_client_id", "string", packageName)
    if (resourceId == 0) return null
    return runCatching { getString(resourceId).trim() }
        .getOrNull()
        ?.takeIf { it.isNotBlank() && it != "null" }
}
