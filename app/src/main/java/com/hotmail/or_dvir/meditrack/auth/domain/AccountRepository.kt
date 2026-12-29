package com.hotmail.or_dvir.meditrack.auth.domain

import com.hotmail.or_dvir.meditrack.core.domain.EmptyResult
import com.hotmail.or_dvir.meditrack.core.domain.Result
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    suspend fun ensureAccountDocument(uid: String): Result<AccountDocument, AccountDocError>
    fun observeAccountDocument(uid: String): Flow<Result<AccountDocument?, AccountDocError>>
    suspend fun acceptDisclaimer(uid: String, version: Int): EmptyResult<AccountDocError>

    suspend fun setDeletionMarkerServerConfirmed(uid: String): EmptyResult<DeleteAccountError>
    suspend fun readDeletionProgressSnapshot(uid: String): Result<DeletionProgressSnapshot, DeleteAccountError>
    suspend fun deleteAllUserImages(
        uid: String,
        onProgress: (deleted: Int, total: Int) -> Unit,
    ): EmptyResult<DeleteAccountError>

    suspend fun deleteAllUserData(
        uid: String,
        onProgress: (deleted: Int, total: Int) -> Unit,
    ): EmptyResult<DeleteAccountError>
}
