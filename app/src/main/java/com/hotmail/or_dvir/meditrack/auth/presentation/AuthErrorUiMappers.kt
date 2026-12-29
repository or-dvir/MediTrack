package com.hotmail.or_dvir.meditrack.auth.presentation

import com.hotmail.or_dvir.meditrack.R
import com.hotmail.or_dvir.meditrack.auth.domain.AccountDocError
import com.hotmail.or_dvir.meditrack.auth.domain.AuthValidator
import com.hotmail.or_dvir.meditrack.auth.domain.DeleteAccountError
import com.hotmail.or_dvir.meditrack.auth.domain.EmailValidationError
import com.hotmail.or_dvir.meditrack.auth.domain.GoogleSignInError
import com.hotmail.or_dvir.meditrack.auth.domain.LoginError
import com.hotmail.or_dvir.meditrack.auth.domain.PasswordResetError
import com.hotmail.or_dvir.meditrack.auth.domain.PasswordValidationError
import com.hotmail.or_dvir.meditrack.auth.domain.ReauthError
import com.hotmail.or_dvir.meditrack.auth.domain.RegisterError
import com.hotmail.or_dvir.meditrack.auth.domain.VerificationError
import com.hotmail.or_dvir.meditrack.core.presentation.UiText

fun EmailValidationError.toUiText(): UiText = when (this) {
    EmailValidationError.EMPTY -> UiText.StringResource(R.string.error_email_empty)
    EmailValidationError.INVALID_FORMAT -> UiText.StringResource(R.string.error_email_invalid)
}

fun PasswordValidationError.toUiText(): UiText = when (this) {
    PasswordValidationError.EMPTY -> UiText.StringResource(R.string.error_password_empty)
    PasswordValidationError.TOO_SHORT -> UiText.StringResource(
        R.string.error_password_too_short,
        AuthValidator.MIN_PASSWORD_LENGTH,
    )
}

fun LoginError.toUiText(): UiText = when (this) {
    LoginError.INVALID_EMAIL -> UiText.StringResource(R.string.error_email_invalid)
    LoginError.USER_NOT_FOUND -> UiText.StringResource(R.string.error_user_not_found)
    LoginError.WRONG_PASSWORD -> UiText.StringResource(R.string.error_wrong_password)
    LoginError.INVALID_CREDENTIALS -> UiText.StringResource(R.string.error_invalid_credentials)
    LoginError.USER_DISABLED -> UiText.StringResource(R.string.error_user_disabled)
    LoginError.TOO_MANY_REQUESTS -> UiText.StringResource(R.string.error_too_many_requests)
    LoginError.ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL -> {
        UiText.StringResource(R.string.error_account_exists_different_credential)
    }
    LoginError.NO_INTERNET -> UiText.StringResource(R.string.error_no_internet)
    LoginError.UNKNOWN -> UiText.StringResource(R.string.error_unknown)
}

fun GoogleSignInError.toUiText(): UiText = when (this) {
    GoogleSignInError.CANCELLED -> UiText.DynamicString("")
    GoogleSignInError.NO_CREDENTIAL_AVAILABLE -> UiText.StringResource(R.string.error_google_no_credential)
    GoogleSignInError.ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL -> {
        UiText.StringResource(R.string.error_account_exists_different_credential)
    }
    GoogleSignInError.USER_DISABLED -> UiText.StringResource(R.string.error_user_disabled)
    GoogleSignInError.TOO_MANY_REQUESTS -> UiText.StringResource(R.string.error_too_many_requests)
    GoogleSignInError.NO_INTERNET -> UiText.StringResource(R.string.error_no_internet)
    GoogleSignInError.UNKNOWN -> UiText.StringResource(R.string.error_google_sign_in_failed)
}

fun RegisterError.toUiText(): UiText = when (this) {
    RegisterError.INVALID_EMAIL -> UiText.StringResource(R.string.error_email_invalid)
    RegisterError.WEAK_PASSWORD -> UiText.StringResource(R.string.error_weak_password)
    RegisterError.EMAIL_ALREADY_IN_USE -> UiText.StringResource(R.string.error_email_already_in_use)
    RegisterError.TOO_MANY_REQUESTS -> UiText.StringResource(R.string.error_too_many_requests)
    RegisterError.NO_INTERNET -> UiText.StringResource(R.string.error_no_internet)
    RegisterError.UNKNOWN -> UiText.StringResource(R.string.error_unknown)
}

fun VerificationError.toUiText(forSend: Boolean): UiText = when (this) {
    VerificationError.TOO_MANY_REQUESTS -> UiText.StringResource(R.string.error_too_many_requests)
    VerificationError.NO_INTERNET -> UiText.StringResource(R.string.error_no_internet)
    VerificationError.USER_NOT_FOUND_OR_DISABLED -> UiText.StringResource(R.string.error_user_disabled)
    VerificationError.UNKNOWN -> if (forSend) {
        UiText.StringResource(R.string.error_verification_send_failed)
    } else {
        UiText.StringResource(R.string.error_verification_check_failed)
    }
}

fun PasswordResetError.toUiText(): UiText = when (this) {
    PasswordResetError.INVALID_EMAIL -> UiText.StringResource(R.string.error_email_invalid)
    PasswordResetError.USER_NOT_FOUND -> UiText.StringResource(R.string.error_user_not_found)
    PasswordResetError.TOO_MANY_REQUESTS -> UiText.StringResource(R.string.error_too_many_requests)
    PasswordResetError.NO_INTERNET -> UiText.StringResource(R.string.error_no_internet)
    PasswordResetError.UNKNOWN -> UiText.StringResource(R.string.error_unknown)
}

fun AccountDocError.toUiText(): UiText = when (this) {
    AccountDocError.UNAVAILABLE -> UiText.StringResource(R.string.error_no_internet)
    AccountDocError.NOT_AUTHENTICATED,
    AccountDocError.PERMISSION_DENIED,
    AccountDocError.UNKNOWN -> UiText.StringResource(R.string.error_disclaimer_accept_failed)
}

fun ReauthError.toUiText(): UiText = when (this) {
    ReauthError.WRONG_PASSWORD -> UiText.StringResource(R.string.error_reauth_wrong_password)
    ReauthError.INVALID_CREDENTIALS -> UiText.StringResource(R.string.error_reauth_wrong_password)
    ReauthError.WRONG_ACCOUNT -> UiText.StringResource(R.string.error_reauth_wrong_account)
    ReauthError.CANCELLED -> UiText.DynamicString("")
    ReauthError.NO_CREDENTIAL_AVAILABLE -> UiText.StringResource(R.string.error_google_no_credential)
    ReauthError.TOO_MANY_REQUESTS -> UiText.StringResource(R.string.error_too_many_requests)
    ReauthError.NO_INTERNET -> UiText.StringResource(R.string.error_no_internet)
    ReauthError.UNKNOWN -> UiText.StringResource(R.string.error_reauth_failed)
}

fun DeleteAccountError.toUiText(): UiText = when (this) {
    DeleteAccountError.NO_INTERNET -> UiText.StringResource(R.string.error_deletion_needs_connection)
    DeleteAccountError.QUOTA_EXCEEDED -> UiText.StringResource(R.string.error_deletion_quota_exceeded)
    DeleteAccountError.TIMEOUT -> UiText.StringResource(R.string.error_deletion_timeout)
    DeleteAccountError.REQUIRES_RECENT_LOGIN,
    DeleteAccountError.PERMISSION_DENIED,
    DeleteAccountError.UNKNOWN -> UiText.StringResource(R.string.error_deletion_failed)
}
