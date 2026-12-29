package com.hotmail.or_dvir.meditrack.auth.presentation.navigation

sealed interface GateDecision {
    data object SignedOut : GateDecision
    data class Unverified(val email: String) : GateDecision
    data class DeletionPending(val email: String) : GateDecision
    data object NeedsDisclaimer : GateDecision
    data class Ready(val email: String) : GateDecision
}

/**
 * Pure back-stack transition and reconciliation rules matching SPEC Section 10.6.
 */
object AuthBackStackRules {

    fun initialStackForGate(decision: GateDecision): List<MediTrackRoute> {
        return when (decision) {
            GateDecision.SignedOut -> listOf(MediTrackRoute.Login)
            is GateDecision.Unverified -> listOf(
                MediTrackRoute.Login,
                MediTrackRoute.VerifyEmail(decision.email),
            )
            is GateDecision.DeletionPending -> listOf(
                MediTrackRoute.DeleteAccount(startImmediately = true),
            )
            GateDecision.NeedsDisclaimer -> listOf(MediTrackRoute.Disclaimer)
            is GateDecision.Ready -> listOf(MediTrackRoute.AppReady)
        }
    }

    fun reconcileRestoredStack(
        current: List<MediTrackRoute>,
        decision: GateDecision,
    ): List<MediTrackRoute> {
        if (current.isEmpty()) return initialStackForGate(decision)

        val valid = when (decision) {
            GateDecision.SignedOut -> {
                current.firstOrNull() == MediTrackRoute.Login &&
                    current.all {
                        it is MediTrackRoute.Login ||
                            it is MediTrackRoute.Register ||
                            it is MediTrackRoute.ForgotPassword ||
                            it is MediTrackRoute.ReadOnlyDisclaimer
                    }
            }
            is GateDecision.Unverified -> {
                current == listOf(
                    MediTrackRoute.Login,
                    MediTrackRoute.VerifyEmail(decision.email),
                )
            }
            is GateDecision.DeletionPending -> {
                current.lastOrNull() is MediTrackRoute.DeleteAccount
            }
            GateDecision.NeedsDisclaimer -> {
                current.firstOrNull() == MediTrackRoute.Disclaimer &&
                    current.all {
                        it is MediTrackRoute.Disclaimer || it is MediTrackRoute.DeleteAccount
                    }
            }
            is GateDecision.Ready -> {
                current.firstOrNull() == MediTrackRoute.AppReady &&
                    current.all {
                        it is MediTrackRoute.AppReady ||
                            it is MediTrackRoute.ReadOnlyDisclaimer ||
                            it is MediTrackRoute.DeleteAccount
                    }
            }
        }
        return if (valid) current else initialStackForGate(decision)
    }

    fun stackAfterRegisterSuccess(email: String): List<MediTrackRoute> {
        return listOf(
            MediTrackRoute.Login,
            MediTrackRoute.VerifyEmail(email),
        )
    }

    fun stackAfterLoginUnverified(email: String): List<MediTrackRoute> {
        return listOf(
            MediTrackRoute.Login,
            MediTrackRoute.VerifyEmail(email),
        )
    }
}
