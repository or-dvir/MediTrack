package com.hotmail.or_dvir.meditrack.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hotmail.or_dvir.meditrack.R
import com.hotmail.or_dvir.meditrack.core.designsystem.icons.MediTrackIcons
import com.hotmail.or_dvir.meditrack.core.designsystem.theme.MediTrackTheme

/**
 * Status for a step in the account deletion progress list.
 */
enum class DeletionStepStatus {
    PENDING,
    RUNNING,
    DELETED,
    INCOMPLETE,
}

/**
 * Shared step card with tonal icon badge, title, detail subtitle, and trailing status indicator.
 */
@Composable
fun MediTrackStepCard(
    icon: Painter,
    title: String,
    detail: String,
    status: DeletionStepStatus,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (status == DeletionStepStatus.INCOMPLETE) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }

            StepStatusIndicator(status = status)
        }
    }
}

@Composable
private fun StepStatusIndicator(status: DeletionStepStatus) {
    when (status) {
        DeletionStepStatus.DELETED -> {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = MediTrackIcons.Check,
                    contentDescription = stringResource(R.string.cd_step_completed),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        DeletionStepStatus.RUNNING -> {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp,
            )
        }
        DeletionStepStatus.PENDING -> {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    ),
            )
        }
        DeletionStepStatus.INCOMPLETE -> {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = MediTrackIcons.Close,
                    contentDescription = stringResource(R.string.cd_step_incomplete),
                    tint = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MediTrackStepCardPreview() {
    MediTrackTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MediTrackStepCard(
                    icon = MediTrackIcons.Image,
                    title = "Images",
                    detail = "20 of 20 deleted",
                    status = DeletionStepStatus.DELETED,
                )
                MediTrackStepCard(
                    icon = MediTrackIcons.Database,
                    title = "Data",
                    detail = "Deleting...",
                    status = DeletionStepStatus.RUNNING,
                )
                MediTrackStepCard(
                    icon = MediTrackIcons.Person,
                    title = "Account",
                    detail = "Pending",
                    status = DeletionStepStatus.PENDING,
                )
                MediTrackStepCard(
                    icon = MediTrackIcons.Database,
                    title = "Data",
                    detail = "Incomplete",
                    status = DeletionStepStatus.INCOMPLETE,
                )
            }
        }
    }
}
