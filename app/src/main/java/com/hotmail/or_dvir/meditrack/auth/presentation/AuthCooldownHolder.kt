package com.hotmail.or_dvir.meditrack.auth.presentation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VerificationCooldownState(
    val uid: String? = null,
    val cooldownSeconds: Int = 0,
    val sentCount: Int = 0,
)

/**
 * In-memory, app-scoped holder for authentication cooldown timers and verification send counts.
 * Survives leaving and re-entering screens within the same process and resets on process restart.
 */
class AuthCooldownHolder(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val _loginCooldownSeconds = MutableStateFlow(0)
    val loginCooldownSeconds: StateFlow<Int> = _loginCooldownSeconds.asStateFlow()

    private val _registerCooldownSeconds = MutableStateFlow(0)
    val registerCooldownSeconds: StateFlow<Int> = _registerCooldownSeconds.asStateFlow()

    private val _verificationState = MutableStateFlow(VerificationCooldownState())
    val verificationState: StateFlow<VerificationCooldownState> = _verificationState.asStateFlow()

    private val _resetCooldowns = MutableStateFlow<Map<String, Int>>(emptyMap())
    val resetCooldowns: StateFlow<Map<String, Int>> = _resetCooldowns.asStateFlow()

    private val _inFlightResetEmails = MutableStateFlow<Set<String>>(emptySet())
    val inFlightResetEmails: StateFlow<Set<String>> = _inFlightResetEmails.asStateFlow()

    private var loginJob: Job? = null
    private var registerJob: Job? = null
    private var verificationJob: Job? = null
    private val resetJobs = mutableMapOf<String, Job>()

    fun startLoginCooldown() {
        loginJob?.cancel()
        loginJob = scope.launch {
            for (remaining in COOLDOWN_SECONDS downTo 1) {
                _loginCooldownSeconds.value = remaining
                delay(1_000L)
            }
            _loginCooldownSeconds.value = 0
        }
    }

    fun isLoginBlocked(): Boolean = _loginCooldownSeconds.value > 0

    fun startRegisterCooldown() {
        registerJob?.cancel()
        registerJob = scope.launch {
            for (remaining in COOLDOWN_SECONDS downTo 1) {
                _registerCooldownSeconds.value = remaining
                delay(1_000L)
            }
            _registerCooldownSeconds.value = 0
        }
    }

    fun isRegisterBlocked(): Boolean = _registerCooldownSeconds.value > 0

    fun ensureVerificationUser(uid: String) {
        if (_verificationState.value.uid != uid) {
            verificationJob?.cancel()
            _verificationState.value = VerificationCooldownState(
                uid = uid,
                cooldownSeconds = 0,
                sentCount = 0,
            )
        }
    }

    fun onVerificationInitialSent(uid: String) {
        _verificationState.value = VerificationCooldownState(
            uid = uid,
            cooldownSeconds = COOLDOWN_SECONDS,
            sentCount = 1,
        )
        startVerificationCountdown(uid)
    }

    fun onVerificationResendSucceeded(uid: String) {
        val current = _verificationState.value
        val previousCount = if (current.uid == uid) current.sentCount.coerceAtLeast(1) else 1
        _verificationState.value = VerificationCooldownState(
            uid = uid,
            cooldownSeconds = COOLDOWN_SECONDS,
            sentCount = previousCount + 1,
        )
        startVerificationCountdown(uid)
    }

    fun onVerificationRateLimited(uid: String) {
        val current = _verificationState.value
        val previousCount = if (current.uid == uid) current.sentCount else 0
        _verificationState.value = VerificationCooldownState(
            uid = uid,
            cooldownSeconds = COOLDOWN_SECONDS,
            sentCount = previousCount,
        )
        startVerificationCountdown(uid)
    }

    fun canResendVerification(uid: String): Boolean {
        val current = _verificationState.value
        return current.uid != uid || current.cooldownSeconds <= 0
    }

    fun clearVerification() {
        verificationJob?.cancel()
        _verificationState.value = VerificationCooldownState()
    }

    private fun startVerificationCountdown(uid: String) {
        verificationJob?.cancel()
        verificationJob = scope.launch {
            for (remaining in COOLDOWN_SECONDS downTo 1) {
                _verificationState.update { state ->
                    if (state.uid == uid) state.copy(cooldownSeconds = remaining) else state
                }
                delay(1_000L)
            }
            _verificationState.update { state ->
                if (state.uid == uid) state.copy(cooldownSeconds = 0) else state
            }
        }
    }

    fun normalizeEmailKey(email: String): String = email.trim().lowercase()

    fun resetCooldownFor(email: String): Int {
        val key = normalizeEmailKey(email)
        return _resetCooldowns.value[key] ?: 0
    }

    fun isResetBlocked(email: String): Boolean = resetCooldownFor(email) > 0

    fun tryAcquireResetInFlight(email: String): Boolean {
        val key = normalizeEmailKey(email)
        var acquired = false
        _inFlightResetEmails.update { current ->
            if (key in current) {
                current
            } else {
                acquired = true
                current + key
            }
        }
        return acquired
    }

    fun releaseResetInFlight(email: String) {
        val key = normalizeEmailKey(email)
        _inFlightResetEmails.update { it - key }
    }

    fun startResetCooldown(email: String) {
        val key = normalizeEmailKey(email)
        if (key.isEmpty()) return
        resetJobs[key]?.cancel()
        resetJobs[key] = scope.launch {
            for (remaining in COOLDOWN_SECONDS downTo 1) {
                _resetCooldowns.update { it + (key to remaining) }
                delay(1_000L)
            }
            _resetCooldowns.update { it - key }
            resetJobs.remove(key)
        }
    }

    companion object {
        const val COOLDOWN_SECONDS = 60
    }
}
