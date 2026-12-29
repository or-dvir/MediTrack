package com.hotmail.or_dvir.meditrack.auth.domain

import com.hotmail.or_dvir.meditrack.core.domain.EmptyResult
import com.hotmail.or_dvir.meditrack.core.domain.Result
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authUserFlow: Flow<AuthUser?>
    fun currentUser(): AuthUser?

    suspend fun signInWithEmail(email: String, password: String): Result<AuthUser, LoginError>
    suspend fun signInWithGoogle(idToken: String): Result<AuthUser, GoogleSignInError>
    suspend fun registerWithEmail(email: String, password: String): Result<AuthUser, RegisterError>

    suspend fun sendEmailVerification(): EmptyResult<VerificationError>
    suspend fun reloadAndRefreshUser(): Result<AuthUser, VerificationError>
    suspend fun validateCurrentSessionOnServer(): Result<AuthUser?, VerificationError>

    suspend fun sendPasswordResetEmail(email: String): EmptyResult<PasswordResetError>

    fun isReauthenticationLikelyNeeded(): Boolean
    suspend fun reauthenticateWithPassword(password: String): EmptyResult<ReauthError>
    suspend fun reauthenticateWithGoogle(
        idToken: String,
        expectedEmail: String?,
    ): EmptyResult<ReauthError>

    suspend fun deleteCurrentAuthUser(): EmptyResult<DeleteAccountError>
    suspend fun signOut()
}
