package com.hotmail.or_dvir.meditrack.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hotmail.or_dvir.meditrack.R
import com.hotmail.or_dvir.meditrack.core.designsystem.icons.MediTrackIcons
import com.hotmail.or_dvir.meditrack.core.designsystem.theme.MediTrackTheme

/**
 * Visual and interactive state for [MediTrackPrimaryButton].
 */
enum class PrimaryButtonState {
    ENABLED,
    DISABLED,
    LOADING,
    SUCCESS,
}

/**
 * Pill-shaped primary action button shared across authentication, disclaimer, and deletion screens.
 */
@Composable
fun MediTrackPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: PrimaryButtonState = PrimaryButtonState.ENABLED,
    successContentDescription: String = stringResource(R.string.cd_step_completed),
) {
    val isEnabled = state == PrimaryButtonState.ENABLED
    val keepPrimaryLook = state == PrimaryButtonState.LOADING || state == PrimaryButtonState.SUCCESS
    val colors = if (keepPrimaryLook) {
        ButtonDefaults.buttonColors(
            disabledContainerColor = MaterialTheme.colorScheme.primary,
            disabledContentColor = MaterialTheme.colorScheme.onPrimary,
        )
    } else {
        ButtonDefaults.buttonColors()
    }

    val checkScale by animateFloatAsState(
        targetValue = if (state == PrimaryButtonState.SUCCESS) 1f else 0.5f,
        animationSpec = tween(durationMillis = 180),
        label = "primaryButtonCheckScale",
    )

    Button(
        onClick = onClick,
        enabled = isEnabled,
        shape = CircleShape,
        colors = colors,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
    ) {
        when (state) {
            PrimaryButtonState.ENABLED,
            PrimaryButtonState.DISABLED -> {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
            PrimaryButtonState.LOADING -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp,
                )
            }
            PrimaryButtonState.SUCCESS -> {
                Icon(
                    painter = MediTrackIcons.Check,
                    contentDescription = successContentDescription,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer {
                            scaleX = checkScale
                            scaleY = checkScale
                        },
                )
            }
        }
    }
}

/**
 * Pill-shaped outlined secondary action button (used for Google Sign-In, Cancel, Sign out).
 */
@Composable
fun MediTrackSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: Painter? = null,
    preserveLeadingIconColor: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                painter = leadingIcon,
                contentDescription = null,
                tint = if (preserveLeadingIconColor) {
                    Color.Unspecified
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            },
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Inline primary-colored text action with standard 48dp minimum touch target.
 */
@Composable
fun MediTrackTextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MediTrackButtonsPreview() {
    MediTrackTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MediTrackPrimaryButton(
                    text = "Log in",
                    onClick = {},
                    state = PrimaryButtonState.ENABLED,
                )
                MediTrackPrimaryButton(
                    text = "Log in",
                    onClick = {},
                    state = PrimaryButtonState.DISABLED,
                )
                MediTrackPrimaryButton(
                    text = "Log in",
                    onClick = {},
                    state = PrimaryButtonState.LOADING,
                )
                MediTrackPrimaryButton(
                    text = "Verify",
                    onClick = {},
                    state = PrimaryButtonState.SUCCESS,
                )
                MediTrackSecondaryButton(
                    text = "Continue with Google",
                    onClick = {},
                    leadingIcon = MediTrackIcons.Google,
                    preserveLeadingIconColor = true,
                )
                MediTrackSecondaryButton(
                    text = "Cancel",
                    onClick = {},
                    enabled = false,
                )
                MediTrackTextLink(
                    text = "Forgot password?",
                    onClick = {},
                )
            }
        }
    }
}
