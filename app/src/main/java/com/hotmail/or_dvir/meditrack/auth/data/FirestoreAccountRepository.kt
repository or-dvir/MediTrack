package com.hotmail.or_dvir.meditrack.auth.data

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.hotmail.or_dvir.meditrack.auth.domain.AccountDocError
import com.hotmail.or_dvir.meditrack.auth.domain.AccountDocument
import com.hotmail.or_dvir.meditrack.auth.domain.AccountRepository
import com.hotmail.or_dvir.meditrack.auth.domain.DeleteAccountError
import com.hotmail.or_dvir.meditrack.auth.domain.DeletionProgressSnapshot
import com.hotmail.or_dvir.meditrack.core.data.FirestoreProvider
import com.hotmail.or_dvir.meditrack.core.domain.ConnectivityMonitor
import com.hotmail.or_dvir.meditrack.core.domain.EmptyResult
import com.hotmail.or_dvir.meditrack.core.domain.Result
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Describes a user-scoped Firestore collection or location under `users/{uid}` so future
 * features (profiles, medications, history, encrypted images) can plug into batched account
 * deletion without changing the core deletion orchestrator.
 */
interface UserDeletionLocation {
    val isImageLocation: Boolean
    suspend fun countRemaining(db: FirebaseFirestore, uid: String): Int
    suspend fun deleteAll(
        db: FirebaseFirestore,
        uid: String,
        batchSize: Int,
        stepTimeoutMs: Long,
        onBatchDeleted: (Int) -> Unit,
    )
}

class FirestoreAccountRepository(
    private val firestoreProvider: FirestoreProvider,
    private val connectivityMonitor: ConnectivityMonitor,
    private val deletionLocations: List<UserDeletionLocation> = emptyList(),
) : AccountRepository {

    override suspend fun ensureAccountDocument(
        uid: String,
    ): Result<AccountDocument, AccountDocError> {
        return try {
            val docRef = accountDocRef(uid)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                Result.Success(snapshot.toAccountDocument())
            } else if (!connectivityMonitor.isCurrentlyOnline()) {
                // Offline on first run: do not block on server; disclaimer will be shown.
                Result.Success(AccountDocument())
            } else {
                docRef.set(emptyMap<String, Any>()).await()
                Result.Success(AccountDocument())
            }
        } catch (t: Throwable) {
            Result.Error(t.toAccountDocError())
        }
    }

    override fun observeAccountDocument(
        uid: String,
    ): Flow<Result<AccountDocument?, AccountDocError>> = callbackFlow {
        val listener = accountDocRef(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Result.Error(error.toAccountDocError()))
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(Result.Success(null))
            } else {
                trySend(Result.Success(snapshot.toAccountDocument()))
            }
        }
        awaitClose { listener.remove() }
    }

    override suspend fun acceptDisclaimer(
        uid: String,
        version: Int,
    ): EmptyResult<AccountDocError> {
        return try {
            val docRef = accountDocRef(uid)
            val data = mapOf(
                FIELD_ACCEPTED_DISCLAIMER_VERSION to version,
                FIELD_ACCEPTED_DISCLAIMER_AT to FieldValue.serverTimestamp(),
            )
            // Initiate the write without awaiting server acknowledgment so offline acceptance
            // succeeds immediately once visible in Firestore's local cache.
            docRef.set(data, SetOptions.merge())
            withTimeoutOrNull(LOCAL_CACHE_VISIBILITY_TIMEOUT_MS) {
                while (true) {
                    val cached = runCatching { docRef.get(Source.CACHE).await() }.getOrNull()
                    val storedVersion = cached?.getLong(FIELD_ACCEPTED_DISCLAIMER_VERSION)?.toInt()
                    if (storedVersion != null && storedVersion >= version) {
                        break
                    }
                    delay(LOCAL_CACHE_POLL_MS)
                }
            }
            Result.Success(Unit)
        } catch (t: Throwable) {
            Result.Error(t.toAccountDocError())
        }
    }

    override suspend fun setDeletionMarkerServerConfirmed(
        uid: String,
    ): EmptyResult<DeleteAccountError> {
        if (!connectivityMonitor.isCurrentlyOnline()) {
            return Result.Error(DeleteAccountError.NO_INTERNET)
        }
        return try {
            withTimeout(STEP_TIMEOUT_MS) {
                val docRef = accountDocRef(uid)
                val serverSnapshot = docRef.get(Source.SERVER).await()
                if (!serverSnapshot.exists()) {
                    docRef.set(emptyMap<String, Any>()).await()
                }
                if (serverSnapshot.getBoolean(FIELD_DELETION_PENDING) != true) {
                    docRef.update(
                        mapOf(
                            FIELD_DELETION_PENDING to true,
                            FIELD_DELETION_STARTED_AT to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                }
                val confirmed = docRef.get(Source.SERVER).await()
                if (confirmed.getBoolean(FIELD_DELETION_PENDING) == true) {
                    Result.Success(Unit)
                } else {
                    Result.Error(DeleteAccountError.UNKNOWN)
                }
            }
        } catch (t: Throwable) {
            Result.Error(t.toDeleteAccountError())
        }
    }

    override suspend fun readDeletionProgressSnapshot(
        uid: String,
    ): Result<DeletionProgressSnapshot, DeleteAccountError> {
        if (!connectivityMonitor.isCurrentlyOnline()) {
            return Result.Error(DeleteAccountError.NO_INTERNET)
        }
        return try {
            withTimeout(STEP_TIMEOUT_MS) {
                val db = firestoreProvider.get()
                val imagesRemaining = deletionLocations
                    .filter { it.isImageLocation }
                    .sumOf { it.countRemaining(db, uid) }
                val dataRemaining = deletionLocations
                    .filter { !it.isImageLocation }
                    .sumOf { it.countRemaining(db, uid) }
                val accountDocRemaining = accountDocRef(uid).get(Source.SERVER).await().exists()
                Result.Success(
                    DeletionProgressSnapshot(
                        imagesRemaining = imagesRemaining,
                        dataRemaining = dataRemaining,
                        accountDocRemaining = accountDocRemaining,
                    ),
                )
            }
        } catch (t: Throwable) {
            Result.Error(t.toDeleteAccountError())
        }
    }

    override suspend fun deleteAllUserImages(
        uid: String,
        onProgress: (deleted: Int, total: Int) -> Unit,
    ): EmptyResult<DeleteAccountError> {
        if (!connectivityMonitor.isCurrentlyOnline()) {
            return Result.Error(DeleteAccountError.NO_INTERNET)
        }
        return try {
            val db = firestoreProvider.get()
            val imageLocations = deletionLocations.filter { it.isImageLocation }
            val total = withTimeout(STEP_TIMEOUT_MS) {
                imageLocations.sumOf { it.countRemaining(db, uid) }
            }
            var deleted = 0
            onProgress(deleted, total)
            for (location in imageLocations) {
                if (!connectivityMonitor.isCurrentlyOnline()) {
                    return Result.Error(DeleteAccountError.NO_INTERNET)
                }
                location.deleteAll(
                    db = db,
                    uid = uid,
                    batchSize = MAX_BATCH_SIZE,
                    stepTimeoutMs = STEP_TIMEOUT_MS,
                ) { batchCount ->
                    deleted += batchCount
                    onProgress(deleted, total)
                }
            }
            Result.Success(Unit)
        } catch (t: Throwable) {
            Result.Error(t.toDeleteAccountError())
        }
    }

    override suspend fun deleteAllUserData(
        uid: String,
        onProgress: (deleted: Int, total: Int) -> Unit,
    ): EmptyResult<DeleteAccountError> {
        if (!connectivityMonitor.isCurrentlyOnline()) {
            return Result.Error(DeleteAccountError.NO_INTERNET)
        }
        return try {
            val db = firestoreProvider.get()
            val dataLocations = deletionLocations.filter { !it.isImageLocation }
            val accountDocRef = accountDocRef(uid)
            val (locationsTotal, accountExists) = withTimeout(STEP_TIMEOUT_MS) {
                val locCount = dataLocations.sumOf { it.countRemaining(db, uid) }
                val hasAccountDoc = accountDocRef.get(Source.SERVER).await().exists()
                locCount to hasAccountDoc
            }
            val total = locationsTotal + if (accountExists) 1 else 0
            var deleted = 0
            onProgress(deleted, total)

            for (location in dataLocations) {
                if (!connectivityMonitor.isCurrentlyOnline()) {
                    return Result.Error(DeleteAccountError.NO_INTERNET)
                }
                location.deleteAll(
                    db = db,
                    uid = uid,
                    batchSize = MAX_BATCH_SIZE,
                    stepTimeoutMs = STEP_TIMEOUT_MS,
                ) { batchCount ->
                    deleted += batchCount
                    onProgress(deleted, total)
                }
            }

            // Delete the account document very last so the deletionPending marker remains active
            // as long as any user data exists.
            if (accountExists) {
                if (!connectivityMonitor.isCurrentlyOnline()) {
                    return Result.Error(DeleteAccountError.NO_INTERNET)
                }
                withTimeout(STEP_TIMEOUT_MS) {
                    accountDocRef.delete().await()
                }
                deleted += 1
                onProgress(deleted, total)
            }
            Result.Success(Unit)
        } catch (t: Throwable) {
            Result.Error(t.toDeleteAccountError())
        }
    }

    private fun accountDocRef(uid: String): DocumentReference {
        return firestoreProvider.get().collection(USERS_COLLECTION).document(uid)
    }

    private fun DocumentSnapshot.toAccountDocument(): AccountDocument {
        return AccountDocument(
            acceptedDisclaimerVersion = getLong(FIELD_ACCEPTED_DISCLAIMER_VERSION)?.toInt() ?: 0,
            deletionPending = getBoolean(FIELD_DELETION_PENDING) == true,
        )
    }

    private companion object {
        const val USERS_COLLECTION = "users"
        const val FIELD_ACCEPTED_DISCLAIMER_VERSION = "acceptedDisclaimerVersion"
        const val FIELD_ACCEPTED_DISCLAIMER_AT = "acceptedDisclaimerAt"
        const val FIELD_DELETION_PENDING = "deletionPending"
        const val FIELD_DELETION_STARTED_AT = "deletionStartedAt"

        const val MAX_BATCH_SIZE = 450
        const val STEP_TIMEOUT_MS = 30_000L
        const val LOCAL_CACHE_VISIBILITY_TIMEOUT_MS = 1_500L
        const val LOCAL_CACHE_POLL_MS = 25L
    }
}
