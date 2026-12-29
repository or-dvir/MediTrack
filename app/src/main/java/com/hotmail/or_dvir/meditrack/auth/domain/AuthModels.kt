package com.hotmail.or_dvir.meditrack.auth.domain

enum class AuthProviderType {
    PASSWORD,
    GOOGLE,
}

data class AuthUser(
    val uid: String,
    val email: String?,
    val isEmailVerified: Boolean,
    val signInMethods: Set<AuthProviderType>,
    val lastSignInTimestampMillis: Long?,
)

data class AccountDocument(
    val acceptedDisclaimerVersion: Int = 0,
    val deletionPending: Boolean = false,
)

data class DeletionProgressSnapshot(
    val imagesRemaining: Int,
    val dataRemaining: Int,
    val accountDocRemaining: Boolean,
)
