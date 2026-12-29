package com.hotmail.or_dvir.meditrack.auth.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hotmail.or_dvir.meditrack.core.presentation.ObserveAsEvents
import org.koin.compose.koinInject

@Composable
fun MediTrackNavHost(
    gateCoordinator: AppGateCoordinator = koinInject(),
) {
    val gateUiState by gateCoordinator.gateUiState.collectAsStateWithLifecycle()

    when (val state = gateUiState) {
        GateUiState.Loading -> {
            Scaffold { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
        is GateUiState.Resolved -> {
            MediTrackResolvedNavDisplay(
                initialDecision = state.decision,
                gateCoordinator = gateCoordinator,
            )
        }
    }
}

@Composable
private fun MediTrackResolvedNavDisplay(
    initialDecision: GateDecision,
    gateCoordinator: AppGateCoordinator,
) {
    val initialRoutes = AuthBackStackRules.initialStackForGate(initialDecision)
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(*initialRoutes.toTypedArray())

    // Reconcile a process-death-restored back stack against the current gate result once.
    LaunchedEffect(Unit) {
        val currentRoutes = backStack.filterIsInstance<MediTrackRoute>()
        val reconciled = AuthBackStackRules.reconcileRestoredStack(currentRoutes, initialDecision)
        if (currentRoutes != reconciled) {
            backStack.replaceAll(reconciled)
        }
    }

    ObserveAsEvents(gateCoordinator.events) { event ->
        when (event) {
            is GateNavigationEvent.ApplyGate -> {
                backStack.replaceAll(AuthBackStackRules.initialStackForGate(event.decision))
            }
            is GateNavigationEvent.ClearToLogin -> {
                backStack.replaceAll(listOf(MediTrackRoute.Login))
            }
            is GateNavigationEvent.OpenVerifyAfterRegistration -> {
                backStack.replaceAll(AuthBackStackRules.stackAfterRegisterSuccess(event.email))
            }
        }
    }

    val gateUiState by gateCoordinator.gateUiState.collectAsStateWithLifecycle()
    val resolvedEmail = when (val resolved = (gateUiState as? GateUiState.Resolved)?.decision) {
        is GateDecision.Ready -> resolved.email
        is GateDecision.DeletionPending -> resolved.email
        is GateDecision.Unverified -> resolved.email
        else -> ""
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<MediTrackRoute.Login> {
                PlaceholderRouteScreen("Login")
            }
            entry<MediTrackRoute.Register> {
                PlaceholderRouteScreen("Register")
            }
            entry<MediTrackRoute.VerifyEmail> { key ->
                PlaceholderRouteScreen("VerifyEmail: ${key.email}")
            }
            entry<MediTrackRoute.ForgotPassword> { key ->
                PlaceholderRouteScreen("ForgotPassword: ${key.prefilledEmail}")
            }
            entry<MediTrackRoute.Disclaimer> {
                PlaceholderRouteScreen("Disclaimer")
            }
            entry<MediTrackRoute.ReadOnlyDisclaimer> {
                PlaceholderRouteScreen("ReadOnlyDisclaimer")
            }
            entry<MediTrackRoute.DeleteAccount> { key ->
                PlaceholderRouteScreen("DeleteAccount: auto=${key.startImmediately}")
            }
            entry<MediTrackRoute.AppReady> {
                AppReadyPlaceholderScreen(
                    email = resolvedEmail,
                    onSignOutClick = gateCoordinator::signOutManually,
                    onDeleteAccountClick = {
                        backStack.add(MediTrackRoute.DeleteAccount(startImmediately = false))
                    },
                )
            }
        },
    )
}

@Composable
private fun PlaceholderRouteScreen(label: String) {
    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = label)
        }
    }
}

private fun NavBackStack<NavKey>.replaceAll(routes: List<MediTrackRoute>) {
    clear()
    addAll(routes)
}
