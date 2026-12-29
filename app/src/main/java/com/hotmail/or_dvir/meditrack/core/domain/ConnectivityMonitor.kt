package com.hotmail.or_dvir.meditrack.core.domain

import kotlinx.coroutines.flow.StateFlow

/**
 * Observes and queries whether the device currently has validated internet connectivity.
 */
interface ConnectivityMonitor {
    val isOnline: StateFlow<Boolean>
    fun isCurrentlyOnline(): Boolean
}
