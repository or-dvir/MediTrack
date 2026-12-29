package com.hotmail.or_dvir.meditrack.auth.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation 3 keys for the authentication, disclaimer, account deletion, and ready placeholder flows.
 */
@Serializable
sealed interface MediTrackRoute : NavKey {

    @Serializable
    data object Login : MediTrackRoute

    @Serializable
    data object Register : MediTrackRoute

    @Serializable
    data class VerifyEmail(val email: String) : MediTrackRoute

    @Serializable
    data class ForgotPassword(val prefilledEmail: String = "") : MediTrackRoute

    @Serializable
    data object Disclaimer : MediTrackRoute

    @Serializable
    data object ReadOnlyDisclaimer : MediTrackRoute

    @Serializable
    data class DeleteAccount(val startImmediately: Boolean = false) : MediTrackRoute

    @Serializable
    data object AppReady : MediTrackRoute
}
