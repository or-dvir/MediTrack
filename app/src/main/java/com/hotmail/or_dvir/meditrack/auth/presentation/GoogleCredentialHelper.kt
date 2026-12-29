package com.hotmail.or_dvir.meditrack.auth.presentation

import android.content.Context
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.hotmail.or_dvir.meditrack.auth.domain.GoogleSignInError
import com.hotmail.or_dvir.meditrack.core.domain.Result
import kotlinx.coroutines.CancellationException

data class GoogleIdCredentialResult(
    val idToken: String,
    val email: String,
)

/**
 * Invokes Android's Credential Manager UI using an Activity [Context] to obtain a Google ID token.
 */
object GoogleCredentialHelper {

    suspend fun requestGoogleIdToken(
        activityContext: Context,
    ): Result<GoogleIdCredentialResult, GoogleSignInError> {
        val webClientIdRes = activityContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            activityContext.packageName,
        )
        if (webClientIdRes == 0) {
            return Result.Error(GoogleSignInError.UNKNOWN)
        }
        val webClientId = activityContext.getString(webClientIdRes)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val response = CredentialManager.create(activityContext).getCredential(
                context = activityContext,
                request = request,
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Result.Success(
                    GoogleIdCredentialResult(
                        idToken = googleCredential.idToken,
                        email = googleCredential.id,
                    ),
                )
            } else {
                Result.Error(GoogleSignInError.UNKNOWN)
            }
        } catch (_: GetCredentialCancellationException) {
            Result.Error(GoogleSignInError.CANCELLED)
        } catch (_: NoCredentialException) {
            Result.Error(GoogleSignInError.NO_CREDENTIAL_AVAILABLE)
        } catch (_: GoogleIdTokenParsingException) {
            Result.Error(GoogleSignInError.UNKNOWN)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(GoogleSignInError.UNKNOWN)
        }
    }
}
