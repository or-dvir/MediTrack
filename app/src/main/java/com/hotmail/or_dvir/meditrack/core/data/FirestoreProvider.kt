package com.hotmail.or_dvir.meditrack.core.data

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

/**
 * Provides the active [FirebaseFirestore] instance and safely wipes local persistence on sign-out.
 *
 * Because [FirebaseFirestore.terminate] permanently closes an instance for the process, holding
 * a plain singleton would fail if another user signs in during the same process. Callers acquire
 * the current instance through [get] so a fresh instance is obtained after [clearAndReset].
 */
class FirestoreProvider {

    private val mutex = Mutex()

    @Volatile
    private var instance: FirebaseFirestore = Firebase.firestore

    fun get(): FirebaseFirestore = instance

    /**
     * Terminates the current Firestore client, clears cached documents and pending writes from
     * disk, and prepares a fresh instance for any subsequent session in the same process.
     */
    suspend fun clearAndReset() {
        mutex.withLock {
            val current = instance
            try {
                current.terminate().await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Best-effort termination before clearing persistence.
            }
            try {
                current.clearPersistence().await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Best-effort local cache wipe on sign-out.
            }
            instance = Firebase.firestore
        }
    }
}
