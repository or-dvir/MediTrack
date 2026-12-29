package com.hotmail.or_dvir.meditrack.auth.domain

import com.hotmail.or_dvir.meditrack.core.domain.DomainError

enum class LoginError : DomainError {
    INVALID_EMAIL,
    USER_NOT_FOUND,
    WRONG_PASSWORD,
    INVALID_CREDENTIALS,
    USER_DISABLED,
    TOO_MANY_REQUESTS,
    ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL,
    NO_INTERNET,
    UNKNOWN,
}

enum class GoogleSignInError : DomainError {
    CANCELLED,
    NO_CREDENTIAL_AVAILABLE,
    ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL,
    USER_DISABLED,
    TOO_MANY_REQUESTS,
    NO_INTERNET,
    UNKNOWN,
}

enum class RegisterError : DomainError {
    INVALID_EMAIL,
    WEAK_PASSWORD,
    EMAIL_ALREADY_IN_USE,
    TOO_MANY_REQUESTS,
    NO_INTERNET,
    UNKNOWN,
}

enum class VerificationError : DomainError {
    TOO_MANY_REQUESTS,
    NO_INTERNET,
    USER_NOT_FOUND_OR_DISABLED,
    UNKNOWN,
}

enum class PasswordResetError : DomainError {
    INVALID_EMAIL,
    USER_NOT_FOUND,
    TOO_MANY_REQUESTS,
    NO_INTERNET,
    UNKNOWN,
}

enum class AccountDocError : DomainError {
    NOT_AUTHENTICATED,
    PERMISSION_DENIED,
    UNAVAILABLE,
    UNKNOWN,
}

enum class ReauthError : DomainError {
    WRONG_PASSWORD,
    INVALID_CREDENTIALS,
    WRONG_ACCOUNT,
    CANCELLED,
    NO_CREDENTIAL_AVAILABLE,
    TOO_MANY_REQUESTS,
    NO_INTERNET,
    UNKNOWN,
}

enum class DeleteAccountError : DomainError {
    REQUIRES_RECENT_LOGIN,
    NO_INTERNET,
    QUOTA_EXCEEDED,
    TIMEOUT,
    PERMISSION_DENIED,
    UNKNOWN,
}

enum class PasswordValidationError : DomainError {
    EMPTY,
    TOO_SHORT,
}

enum class EmailValidationError : DomainError {
    EMPTY,
    INVALID_FORMAT,
}
