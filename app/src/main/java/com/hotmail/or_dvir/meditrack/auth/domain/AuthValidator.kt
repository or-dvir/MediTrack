package com.hotmail.or_dvir.meditrack.auth.domain

import com.hotmail.or_dvir.meditrack.core.domain.EmptyResult
import com.hotmail.or_dvir.meditrack.core.domain.Result

interface EmailPatternMatcher {
    fun matches(email: String): Boolean
}

object AuthValidator {
    const val MIN_PASSWORD_LENGTH = 6

    fun trimNonPassword(value: String): String = value.trim()

    fun validateEmail(
        rawEmail: String,
        patternMatcher: EmailPatternMatcher,
    ): Result<String, EmailValidationError> {
        val trimmed = trimNonPassword(rawEmail)
        if (trimmed.isEmpty()) {
            return Result.Error(EmailValidationError.EMPTY)
        }
        if (!patternMatcher.matches(trimmed)) {
            return Result.Error(EmailValidationError.INVALID_FORMAT)
        }
        return Result.Success(trimmed)
    }

    fun validatePassword(password: String): EmptyResult<PasswordValidationError> {
        if (password.isEmpty()) {
            return Result.Error(PasswordValidationError.EMPTY)
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Result.Error(PasswordValidationError.TOO_SHORT)
        }
        return Result.Success(Unit)
    }
}
