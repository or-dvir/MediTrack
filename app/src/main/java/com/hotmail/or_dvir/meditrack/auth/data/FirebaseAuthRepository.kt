package com.hotmail.or_dvir.meditrack.auth.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.Firebase
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.hotmail.or_dvir.meditrack.auth.domain.AuthProviderType
import com.hotmail.or_dvir.meditrack.auth.domain.AuthRepository
import com.hotmail.or_dvir.meditrack.auth.domain.AuthUser
import com.hotmail.or_dvir.meditrack.auth.domain.DeleteAccountError
import com.hotmail.or_dvir.meditrack.auth.domain.GoogleSignInError
import com.hotmail.or_dvir.meditrack.auth.domain.LoginError
import com.hotmail.or_dvir.meditrack.auth.domain.PasswordResetError
import com.hotmail.or_dvir.meditrack.auth.domain.ReauthError
import com.hotmail.or_dvir.meditrack.auth.domain.RegisterError
import com.hotmail.or_dvir.meditrack.auth.domain.VerificationError
import com.hotmail.or_dvir.meditrack.core.data.FirestoreProvider
import com.hotmail.or_dvir.meditrack.core.domain.ConnectivityMonitor
import com.hotmail.or_dvir.meditrack.core.domain.EmptyResult
import com.hotmail.or_dvir.meditrack.core.domain.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import java.util.Locale

class FirebaseAuthRepository(
    private val context: Context,
    private val firestoreProvider: FirestoreProvider,
    private val connectivityMonitor: ConnectivityMonitor,
) : AuthRepository {

    private val firebaseAuth: FirebaseAuth = Firebase.auth

    override val authUserFlow: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.IdTokenListener { auth ->
            trySend(auth.currentUser?.toAuthUser())
        }
        firebaseAuth.addIdTokenListener(listener)
        trySend(firebaseAuth.currentUser?.toAuthUser())
        awaitClose {
            firebaseAuth.removeIdTokenListener(listener)
        }
    }.distinctUntilChanged()

    override fun currentUser(): AuthUser? = firebaseAuth.currentUser?.toAuthUser()

    override suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<AuthUser, LoginError> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user?.toAuthUser()
                ?: return Result.Error(LoginError.UNKNOWN)
            Result.Success(user)
        } catch (t: Throwable) {
            Result.Error(t.toLoginError())
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<AuthUser, GoogleSignInError> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user?.toAuthUser()
                ?: return Result.Error(GoogleSignInError.UNKNOWN)
            Result.Success(user)
        } catch (t: Throwable) {
            Result.Error(t.toGoogleSignInError())
        }
    }

    override suspend fun registerWithEmail(
        email: String,
        password: String,
    ): Result<AuthUser, RegisterError> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user?.toAuthUser()
                ?: return Result.Error(RegisterError.UNKNOWN)
            Result.Success(user)
        } catch (t: Throwable) {
            Result.Error(t.toRegisterError())
        }
    }

    override suspend fun sendEmailVerification(): EmptyResult<VerificationError> {
        val user = firebaseAuth.currentUser
            ?: return Result.Error(VerificationError.USER_NOT_FOUND_OR_DISABLED)
        return try {
            firebaseAuth.setLanguageCode(Locale.getDefault().toLanguageTag())
            user.sendEmailVerification().await()
            Result.Success(Unit)
        } catch (t: Throwable) {
            Result.Error(t.toVerificationError())
        }
    }

    override suspend fun reloadAndRefreshUser(): Result<AuthUser, VerificationError> {
        val user = firebaseAuth.currentUser
            ?: return Result.Error(VerificationError.USER_NOT_FOUND_OR_DISABLED)
        return try {
            user.reload().await()
            val refreshed = firebaseAuth.currentUser
                ?: return Result.Error(VerificationError.USER_NOT_FOUND_OR_DISABLED)
            if (refreshed.isEmailVerified) {
                // Force ID token refresh so Firestore security rules immediately observe
                // the updated email_verified claim.
                refreshed.getIdToken(true).await()
            }
            Result.Success(refreshed.toAuthUser())
        } catch (t: Throwable) {
            Result.Error(t.toVerificationError())
        }
    }

    override suspend fun validateCurrentSessionOnServer(): Result<AuthUser?, VerificationError> {
        val user = firebaseAuth.currentUser ?: return Result.Success(null)
        if (!connectivityMonitor.isCurrentlyOnline()) {
            return Result.Success(user.toAuthUser())
        }
        return try {
            user.getIdToken(true).await()
            user.reload().await()
            Result.Success(firebaseAuth.currentUser?.toAuthUser())
        } catch (_: FirebaseAuthInvalidUserException) {
            signOut()
            Result.Success(null)
        } catch (t: Throwable) {
            Result.Error(t.toVerificationError())
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): EmptyResult<PasswordResetError> {
        return try {
            firebaseAuth.setLanguageCode(Locale.getDefault().toLanguageTag())
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.Success(Unit)
        } catch (t: Throwable) {
            Result.Error(t.toPasswordResetError())
        }
    }

    override fun isReauthenticationLikelyNeeded(): Boolean {
        val lastSignIn = firebaseAuth.currentUser?.metadata?.lastSignInTimestamp ?: return true
        val elapsedMs = System.currentTimeMillis() - lastSignIn
        return elapsedMs > RECENT_SIGN_IN_WINDOW_MS
    }

    override suspend fun reauthenticateWithPassword(password: String): EmptyResult<ReauthError> {
        val user = firebaseAuth.currentUser ?: return Result.Error(ReauthError.UNKNOWN)
        val email = user.email ?: return Result.Error(ReauthError.UNKNOWN)
        return try {
            val credential = EmailAuthProvider.getCredential(email, password)
            user.reauthenticate(credential).await()
            Result.Success(Unit)
        } catch (t: Throwable) {
            Result.Error(t.toReauthError())
        }
    }

    override suspend fun reauthenticateWithGoogle(
        idToken: String,
        expectedEmail: String?,
    ): EmptyResult<ReauthError> {
        val user = firebaseAuth.currentUser ?: return Result.Error(ReauthError.UNKNOWN)
        val currentEmail = user.email
        if (currentEmail != null && expectedEmail != null &&
            !currentEmail.equals(expectedEmail, ignoreCase = true)
        ) {
            return Result.Error(ReauthError.WRONG_ACCOUNT)
        }
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            user.reauthenticate(credential).await()
            Result.Success(Unit)
        } catch (t: Throwable) {
            Result.Error(t.toReauthError())
        }
    }

    override suspend fun deleteCurrentAuthUser(): EmptyResult<DeleteAccountError> {
        val user = firebaseAuth.currentUser ?: return Result.Error(DeleteAccountError.UNKNOWN)
        return try {
            user.delete().await()
            firestoreProvider.clearAndReset()
            clearCredentialManagerState()
            Result.Success(Unit)
        } catch (t: Throwable) {
            Result.Error(t.toDeleteAccountError())
        }
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
        clearCredentialManagerState()
        firestoreProvider.clearAndReset()
    }

    private suspend fun clearCredentialManagerState() {
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort clear of Credential Manager session state.
        }
    }

    private fun FirebaseUser.toAuthUser(): AuthUser {
        val providers = providerData.mapNotNull { info ->
            when (info.providerId) {
                EmailAuthProvider.PROVIDER_ID -> AuthProviderType.PASSWORD
                GoogleAuthProvider.PROVIDER_ID -> AuthProviderType.GOOGLE
                else -> null
            }
        }.toSet()
        return AuthUser(
            uid = uid,
            email = email,
            isEmailVerified = isEmailVerified,
            signInMethods = providers,
            lastSignInTimestampMillis = metadata?.lastSignInTimestamp,
        )
    }

    private companion object {
        const val RECENT_SIGN_IN_WINDOW_MS = 4 * 60 * 1000L
    }
}
