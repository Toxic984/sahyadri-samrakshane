package com.sahyadri.samrakshaneapp

    import android.content.Context
    import android.content.Intent
    import androidx.activity.result.IntentSenderRequest
    import com.google.android.gms.auth.api.identity.BeginSignInRequest
    import com.google.android.gms.auth.api.identity.Identity
    import com.google.android.gms.auth.api.identity.SignInClient
    import com.google.firebase.auth.FirebaseAuth
    import com.google.firebase.auth.GoogleAuthProvider
    import kotlinx.coroutines.tasks.await

    class GoogleAuthManager(
        private val context: Context
    ) {

        private val oneTapClient: SignInClient = Identity.getSignInClient(context)

        private val auth = FirebaseAuth.getInstance()

        private val signInRequest = BeginSignInRequest.builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setServerClientId(context.getString(R.string.web_client_id))
                    .setFilterByAuthorizedAccounts(false)
                    .build()
            )
            .setAutoSelectEnabled(true)
            .build()

        suspend fun signIn(): IntentSenderRequest? {
            val result = oneTapClient.beginSignIn(signInRequest).await()

            return IntentSenderRequest.Builder(
                result.pendingIntent.intentSender
            ).build()
        }

        suspend fun signInWithIntent(intent: Intent): Boolean {

            val credential = oneTapClient.getSignInCredentialFromIntent(intent)

            val googleIdToken = credential.googleIdToken

            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)

            auth.signInWithCredential(firebaseCredential).await()

            return auth.currentUser != null
        }

        fun signOut() {
            auth.signOut()
        }

        fun getCurrentUser() = auth.currentUser
    }