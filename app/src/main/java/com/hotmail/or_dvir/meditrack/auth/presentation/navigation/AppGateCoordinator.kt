package com.hotmail.or_dvir.meditrack.auth.presentation.navigation

import com.hotmail.or_dvir.meditrack.R
import com.hotmail.or_dvir.meditrack.auth.domain.AccountDocument
import com.hotmail.or_dvir.meditrack.auth.domain.AccountRepository
import com.hotmail.or_dvir.meditrack.auth.domain.AuthRepository
import com.hotmail.or_dvir.meditrack.auth.domain.AuthUser
import com.hotmail.or_dvir.meditrack.auth.domain.DisclaimerConfig
import com.hotmail.or_dvir.meditrack.auth.presentation.AuthCooldownHolder
import com.hotmail.or_dvir.meditrack.core.domain.ConnectivityMonitor
import com.hotmail.or_dvir.meditrack.core.domain.Result
import com.hotmail.or_dvir.meditrack.core.presentation.UiText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface GateUiState {
    data object Loading : GateUiState
    data class Resolved(val decision: GateDecision) : GateUiState
}

sealed interface GateNavigationEvent {
    data class ApplyGate(
        val decision: GateDecision,
        val bannerMessage: UiText? = null,
    ) : GateNavigationEvent

    data class ClearToLogin(val snackbarMessage: UiText? = null) : GateNavigationEvent
    data class OpenVerifyAfterRegistration(val email: String) : GateNavigationEvent
}

/**
 * Coordinates the app-level authentication/disclaimer/deletion gate and live Firebase
 * session/account-document listeners per SPEC Section 10.6.
 */
class AppGateCoordinator(
    private val authRepository: AuthRepository,
    private val accountRepository: AccountRepository,
    private val connectivityMonitor: ConnectivityMonitor,
    private val cooldownHolder: AuthCooldownHolder,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) {
    private val _gateUiState = MutableStateFlow<GateUiState>(GateUiState.Loading)
    val gateUiState: StateFlow<GateUiState> = _gateUiState.asStateFlow()

    private val _events = Channel<GateNavigationEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _loginSnackbar = MutableStateFlow<UiText?>(null)
    val loginSnackbar: StateFlow<UiText?> = _loginSnackbar.asStateFlow()

    private val _disclaimerBanner = MutableStateFlow<UiText?>(null)
    val disclaimerBanner: StateFlow<UiText?> = _disclaimerBanner.asStateFlow()

    private var accountObserverJob: Job? = null
    private var observedUid: String? = null
    private var lastObservedAuthUid: String? = authRepository.currentUser()?.uid
    private var lastAccountDoc: AccountDocument? = null

    @Volatile
    private var isManualSignOutInProgress = false

    @Volatile
    private var isExpectingDeletionSignOut = false

    @Volatile
    private var isDeletionRunningOnThisDevice = false

    init {
        observeAuthSessionChanges()
        evaluateAtLaunch()
    }

    fun setDeletionRunningOnThisDevice(running: Boolean) {
        isDeletionRunningOnThisDevice = running
    }

    fun setExpectingDeletionSignOut(expecting: Boolean) {
        isExpectingDeletionSignOut = expecting
    }

    fun consumeLoginSnackbar() {
        _loginSnackbar.value = null
    }

    fun consumeDisclaimerBanner() {
        _disclaimerBanner.value = null
    }

    fun evaluateAtLaunch() {
        scope.launch {
            val cachedUser = authRepository.currentUser()
            if (cachedUser == null) {
                stopAccountObserver()
                setDecision(GateDecision.SignedOut, emitEvent = false)
                return@launch
            }

            if (!cachedUser.isEmailVerified) {
                val userAfterCheck = if (connectivityMonitor.isCurrentlyOnline()) {
                    when (val refresh = authRepository.reloadAndRefreshUser()) {
                        is Result.Success -> refresh.data
                        is Result.Error -> cachedUser
                    }
                } else {
                    cachedUser
                }

                if (!userAfterCheck.isEmailVerified) {
                    stopAccountObserver()
                    setDecision(
                        GateDecision.Unverified(userAfterCheck.email.orEmpty()),
                        emitEvent = false,
                    )
                    return@launch
                }
            }

            val validatedUser = when (val session = authRepository.validateCurrentSessionOnServer()) {
                is Result.Success -> session.data
                is Result.Error -> authRepository.currentUser()
            }
            if (validatedUser == null) {
                stopAccountObserver()
                setDecision(GateDecision.SignedOut, emitEvent = false)
                return@launch
            }

            val decision = resolveVerifiedUserDecision(validatedUser)
            setDecision(decision, emitEvent = false)
            startAccountObserver(validatedUser)
        }
    }

    fun onAuthenticated() {
        scope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                stopAccountObserver()
                setDecision(GateDecision.SignedOut, emitEvent = true)
                return@launch
            }
            if (!user.isEmailVerified) {
                stopAccountObserver()
                setDecision(GateDecision.Unverified(user.email.orEmpty()), emitEvent = true)
                return@launch
            }
            val decision = resolveVerifiedUserDecision(user)
            setDecision(decision, emitEvent = true)
            startAccountObserver(user)
        }
    }

    fun onRegistrationSucceeded(email: String) {
        scope.launch {
            stopAccountObserver()
            val decision = GateDecision.Unverified(email)
            _gateUiState.value = GateUiState.Resolved(decision)
            _events.send(GateNavigationEvent.OpenVerifyAfterRegistration(email))
        }
    }

    fun onDisclaimerAccepted() {
        scope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                setDecision(GateDecision.SignedOut, emitEvent = true)
                return@launch
            }
            _disclaimerBanner.value = null
            lastAccountDoc = AccountDocument(
                acceptedDisclaimerVersion = DisclaimerConfig.CURRENT_VERSION,
                deletionPending = false,
            )
            setDecision(GateDecision.Ready(user.email.orEmpty()), emitEvent = true)
        }
    }

    fun signOutManually() {
        scope.launch {
            isManualSignOutInProgress = true
            isExpectingDeletionSignOut = false
            isDeletionRunningOnThisDevice = false
            try {
                stopAccountObserver()
                cooldownHolder.clearVerification()
                authRepository.signOut()
                lastObservedAuthUid = null
                _gateUiState.value = GateUiState.Resolved(GateDecision.SignedOut)
                _events.send(GateNavigationEvent.ClearToLogin(snackbarMessage = null))
            } finally {
                isManualSignOutInProgress = false
            }
        }
    }

    private suspend fun resolveVerifiedUserDecision(user: AuthUser): GateDecision {
        return when (val docResult = accountRepository.ensureAccountDocument(user.uid)) {
            is Result.Success -> {
                val doc = docResult.data
                lastAccountDoc = doc
                when {
                    doc.deletionPending -> GateDecision.DeletionPending(user.email.orEmpty())
                    doc.acceptedDisclaimerVersion < DisclaimerConfig.CURRENT_VERSION -> {
                        GateDecision.NeedsDisclaimer
                    }
                    else -> GateDecision.Ready(user.email.orEmpty())
                }
            }
            is Result.Error -> {
                lastAccountDoc = AccountDocument()
                GateDecision.NeedsDisclaimer
            }
        }
    }

    private fun observeAuthSessionChanges() {
        scope.launch {
            authRepository.authUserFlow.collect { user ->
                val previousUid = lastObservedAuthUid
                lastObservedAuthUid = user?.uid

                if (previousUid != null && user == null) {
                    stopAccountObserver()
                    cooldownHolder.clearVerification()
                    if (isExpectingDeletionSignOut) {
                        isExpectingDeletionSignOut = false
                        isDeletionRunningOnThisDevice = false
                        val message = UiText.StringResource(R.string.msg_account_deleted)
                        _loginSnackbar.value = message
                        _gateUiState.value = GateUiState.Resolved(GateDecision.SignedOut)
                        _events.send(GateNavigationEvent.ClearToLogin(snackbarMessage = message))
                    } else if (!isManualSignOutInProgress && !isDeletionRunningOnThisDevice) {
                        val message = UiText.StringResource(R.string.msg_signed_out_unexpectedly)
                        _loginSnackbar.value = message
                        _gateUiState.value = GateUiState.Resolved(GateDecision.SignedOut)
                        _events.send(GateNavigationEvent.ClearToLogin(snackbarMessage = message))
                    }
                }
            }
        }
    }

    private fun startAccountObserver(user: AuthUser) {
        if (observedUid == user.uid && accountObserverJob?.isActive == true) return
        stopAccountObserver()
        observedUid = user.uid
        accountObserverJob = scope.launch {
            accountRepository.observeAccountDocument(user.uid).collect { result ->
                if (isDeletionRunningOnThisDevice) return@collect
                if (result !is Result.Success) return@collect
                val doc = result.data ?: return@collect

                val previous = lastAccountDoc
                lastAccountDoc = doc

                if (doc.deletionPending && previous?.deletionPending != true) {
                    setDecision(
                        GateDecision.DeletionPending(user.email.orEmpty()),
                        emitEvent = true,
                    )
                    return@collect
                }

                val currentDecision = (_gateUiState.value as? GateUiState.Resolved)?.decision
                val disclaimerRevertedOrOutdated =
                    !doc.deletionPending &&
                        doc.acceptedDisclaimerVersion < DisclaimerConfig.CURRENT_VERSION &&
                        (currentDecision is GateDecision.Ready ||
                            (previous != null &&
                                previous.acceptedDisclaimerVersion >= DisclaimerConfig.CURRENT_VERSION))

                if (disclaimerRevertedOrOutdated) {
                    val banner = UiText.StringResource(R.string.msg_accept_disclaimer_again)
                    _disclaimerBanner.value = banner
                    setDecision(
                        GateDecision.NeedsDisclaimer,
                        emitEvent = true,
                        bannerMessage = banner,
                    )
                }
            }
        }
    }

    private fun stopAccountObserver() {
        accountObserverJob?.cancel()
        accountObserverJob = null
        observedUid = null
        lastAccountDoc = null
    }

    private suspend fun setDecision(
        decision: GateDecision,
        emitEvent: Boolean,
        bannerMessage: UiText? = null,
    ) {
        _gateUiState.value = GateUiState.Resolved(decision)
        if (emitEvent) {
            _events.send(GateNavigationEvent.ApplyGate(decision, bannerMessage))
        }
    }
}
