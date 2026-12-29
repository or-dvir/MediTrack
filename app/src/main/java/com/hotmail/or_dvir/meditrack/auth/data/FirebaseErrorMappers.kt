package com.hotmail.or_dvir.meditrack.auth.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.hotmail.or_dvir.meditrack.auth.domain.AccountDocError
import com.hotmail.or_dvir.meditrack.auth.domain.DeleteAccountError
import com.hotmail.or_dvir.meditrack.auth.domain.GoogleSignInError
import com.hotmail.or_dvir.meditrack.auth.domain.LoginError
import com.hotmail.or_dvir.meditrack.auth.domain.PasswordResetError
import com.hotmail.or_dvir.meditrack.auth.domain.ReauthError
import com.hotmail.or_dvir.meditrack.auth.domain.RegisterError
import com.hotmail.or_dvir.meditrack.auth.domain.VerificationError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException

internal fun Throwable.rethrowIfCoroutineCancelled() {
    if (this is CancellationException && this !is TimeoutCancellationException) {
        throw this
    }
}

internal fun Throwable.toLoginError(): LoginError {
    rethrowIfCoroutineCancelled()
    return when (this) {
        is FirebaseNetworkException -> LoginError.NO_INTERNET
        is FirebaseTooManyRequestsException -> LoginError.TOO_MANY_REQUESTS
        is FirebaseAuthUserCollisionException -> LoginError.ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL
        is FirebaseAuthInvalidUserException -> when (errorCode) {
            "ERROR_USER_DISABLED" -> LoginError.USER_DISABLED
            else -> LoginError.USER_NOT_FOUND
        }
        is FirebaseAuthInvalidCredentialsException -> when (errorCode) {
            "ERROR_INVALID_EMAIL" -> LoginError.INVALID_EMAIL
            "ERROR_WRONG_PASSWORD" -> LoginError.WRONG_PASSWORD
            else -> LoginError.INVALID_CREDENTIALS
        }
        is FirebaseAuthException -> when (errorCode) {
            "ERROR_TOO_MANY_REQUESTS" -> LoginError.TOO_MANY_REQUESTS
            else -> LoginError.UNKNOWN
        }
        else -> LoginError.UNKNOWN
    }
}

internal fun Throwable.toGoogleSignInError(): GoogleSignInError {
    rethrowIfCoroutineCancelled()
    return when (this) {
        is FirebaseNetworkException -> GoogleSignInError.NO_INTERNET
        is FirebaseTooManyRequestsException -> GoogleSignInError.TOO_MANY_REQUESTS
        is FirebaseAuthUserCollisionException -> GoogleSignInError.ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL
        is FirebaseAuthInvalidUserException -> when (errorCode) {
            "ERROR_USER_DISABLED" -> GoogleSignInError.USER_DISABLED
            else -> GoogleSignInError.UNKNOWN
        }
        is FirebaseAuthException -> when (errorCode) {
            "ERROR_TOO_MANY_REQUESTS" -> GoogleSignInError.TOO_MANY_REQUESTS
            else -> GoogleSignInError.UNKNOWN
        }
        else -> GoogleSignInError.UNKNOWN
    }
}

internal fun Throwable.toRegisterError(): RegisterError {
    rethrowIfCoroutineCancelled()
    return when (this) {
        is FirebaseNetworkException -> RegisterError.NO_INTERNET
        is FirebaseTooManyRequestsException -> RegisterError.TOO_MANY_REQUESTS
        is FirebaseAuthWeakPasswordException -> RegisterError.WEAK_PASSWORD
        is FirebaseAuthUserCollisionException -> RegisterError.EMAIL_ALREADY_IN_USE
        is FirebaseAuthInvalidCredentialsException -> when (errorCode) {
            "ERROR_INVALID_EMAIL" -> RegisterError.INVALID_EMAIL
            else -> RegisterError.UNKNOWN
        }
        is FirebaseAuthException -> when (errorCode) {
            "ERROR_TOO_MANY_REQUESTS" -> RegisterError.TOO_MANY_REQUESTS
            else -> RegisterError.UNKNOWN
        }
        else -> RegisterError.UNKNOWN
    }
}

internal fun Throwable.toVerificationError(): VerificationError {
    rethrowIfCoroutineCancelled()
    return when (this) {
        is FirebaseNetworkException -> VerificationError.NO_INTERNET
        is FirebaseTooManyRequestsException -> VerificationError.TOO_MANY_REQUESTS
        is FirebaseAuthInvalidUserException -> VerificationError.USER_NOT_FOUND_OR_DISABLED
        is FirebaseAuthException -> when (errorCode) {
            "ERROR_TOO_MANY_REQUESTS" -> VerificationError.TOO_MANY_REQUESTS
            "ERROR_USER_TOKEN_EXPIRED" -> VerificationError.USER_NOT_FOUND_OR_DISABLED
            else -> VerificationError.UNKNOWN
        }
        else -> VerificationError.UNKNOWN
    }
}

internal fun Throwable.toPasswordResetError(): PasswordResetError {
    rethrowIfCoroutineCancelled()
    return when (this) {
        is FirebaseNetworkException -> PasswordResetError.NO_INTERNET
        is FirebaseTooManyRequestsException -> PasswordResetError.TOO_MANY_REQUESTS
        is FirebaseAuthInvalidUserException -> PasswordResetError.USER_NOT_FOUND
        is FirebaseAuthInvalidCredentialsException -> when (errorCode) {
            "ERROR_INVALID_EMAIL" -> PasswordResetError.INVALID_EMAIL
            else -> PasswordResetError.UNKNOWN
        }
        is FirebaseAuthException -> when (errorCode) {
            "ERROR_TOO_MANY_REQUESTS" -> PasswordResetError.TOO_MANY_REQUESTS
            else -> PasswordResetError.UNKNOWN
        }
        else -> PasswordResetError.UNKNOWN
    }
}

internal fun Throwable.toReauthError(): ReauthError {
    rethrowIfCoroutineCancelled()
    return when (this) {
        is FirebaseNetworkException -> ReauthError.NO_INTERNET
        is FirebaseTooManyRequestsException -> ReauthError.TOO_MANY_REQUESTS
        is FirebaseAuthInvalidCredentialsException -> when (errorCode) {
            "ERROR_WRONG_PASSWORD" -> ReauthError.WRONG_PASSWORD
            "ERROR_USER_MISMATCH" -> ReauthError.WRONG_ACCOUNT
            else -> ReauthError.INVALID_CREDENTIALS
        }
        is FirebaseAuthException -> when (errorCode) {
            "ERROR_USER_MISMATCH" -> ReauthError.WRONG_ACCOUNT
            "ERROR_TOO_MANY_REQUESTS" -> ReauthError.TOO_MANY_REQUESTS
            else -> ReauthError.UNKNOWN
        }
        else -> ReauthError.UNKNOWN
    }
}

internal fun Throwable.toDeleteAccountError(): DeleteAccountError {
    rethrowIfCoroutineCancelled()
    return when (this) {
        is TimeoutCancellationException -> DeleteAccountError.TIMEOUT
        is FirebaseAuthRecentLoginRequiredException -> DeleteAccountError.REQUIRES_RECENT_LOGIN
        is FirebaseNetworkException -> DeleteAccountError.NO_INTERNET
        is FirebaseFirestoreException -> when (code) {
            FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED -> DeleteAccountError.QUOTA_EXCEEDED
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> DeleteAccountError.PERMISSION_DENIED
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> DeleteAccountError.NO_INTERNET
            else -> DeleteAccountError.UNKNOWN
        }
        else -> DeleteAccountError.UNKNOWN
    }
}

internal fun Throwable.toAccountDocError(): AccountDocError {
    rethrowIfCoroutineCancelled()
    return when (this) {
        is FirebaseFirestoreException -> when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> AccountDocError.PERMISSION_DENIED
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> AccountDocError.UNAVAILABLE
            else -> AccountDocError.UNKNOWN
        }
        else -> AccountDocError.UNKNOWN
    }
}
