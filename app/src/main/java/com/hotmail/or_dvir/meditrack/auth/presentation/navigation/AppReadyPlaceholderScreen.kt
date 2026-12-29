package com.hotmail.or_dvir.meditrack.auth.presentation.navigation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hotmail.or_dvir.meditrack.R
import com.hotmail.or_dvir.meditrack.core.designsystem.components.MediTrackPrimaryButton
import com.hotmail.or_dvir.meditrack.core.designsystem.components.MediTrackSecondaryButton
import com.hotmail.or_dvir.meditrack.core.designsystem.theme.MediTrackTheme

/**
 * Minimal placeholder destination shown once authentication and disclaimer are complete,
 * allowing manual testing of sign-out and account deletion until main app screens are designed.
 */
@Composable
fun AppReadyPlaceholderScreen(
    email: String,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.ready_placeholder_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.ready_placeholder_subtitle, email),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(32.dp))
            MediTrackPrimaryButton(
                text = stringResource(R.string.action_sign_out),
                onClick = onSignOutClick,
            )
            Spacer(modifier = Modifier.height(12.dp))
            MediTrackSecondaryButton(
                text = stringResource(R.string.action_delete_account),
                onClick = onDeleteAccountClick,
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AppReadyPlaceholderScreenPreview() {
    MediTrackTheme {
        AppReadyPlaceholderScreen(
            email = "alex@example.com",
            onSignOutClick = {},
            onDeleteAccountClick = {},
        )
    }
}
