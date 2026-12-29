package com.hotmail.or_dvir.meditrack.core.domain

/**
 * Marker interface for typed domain and data errors.
 */
interface DomainError

/**
 * Typed result wrapper used across domain and data layers so expected failures are handled
 * exhaustively without throwing exceptions across layer boundaries.
 */
sealed interface Result<out D, out E : DomainError> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Error<out E : DomainError>(val error: E) : Result<Nothing, E>
}

typealias EmptyResult<E> = Result<Unit, E>

inline fun <T, E : DomainError, R> Result<T, E>.map(
    transform: (T) -> R,
): Result<R, E> {
    return when (this) {
        is Result.Error -> Result.Error(error)
        is Result.Success -> Result.Success(transform(data))
    }
}

inline fun <T, E : DomainError> Result<T, E>.onSuccess(
    action: (T) -> Unit,
): Result<T, E> {
    if (this is Result.Success) {
        action(data)
    }
    return this
}

inline fun <T, E : DomainError> Result<T, E>.onFailure(
    action: (E) -> Unit,
): Result<T, E> {
    if (this is Result.Error) {
        action(error)
    }
    return this
}

fun <T, E : DomainError> Result<T, E>.asEmptyResult(): EmptyResult<E> = map { }
