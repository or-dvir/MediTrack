package com.hotmail.or_dvir.meditrack.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hotmail.or_dvir.meditrack.R
import com.hotmail.or_dvir.meditrack.core.designsystem.icons.MediTrackIcons
import com.hotmail.or_dvir.meditrack.core.designsystem.theme.MediTrackTheme

/**
 * Shared outlined text field with standardized TextBoxError treatment, autofill semantics,
 * IME options, and optional password visibility toggle.
 */
@Composable
fun MediTrackTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    helperText: String? = null,
    errorText: String? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    autofillContentType: ContentType? = null,
    keyboardType: KeyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    autoCorrectEnabled: Boolean = false,
) {
    val isError = errorText != null
    val supportingMessage = errorText ?: helperText
    val fieldModifier = modifier
        .fillMaxWidth()
        .let { base ->
            if (autofillContentType != null) {
                base.semantics { contentType = autofillContentType }
            } else {
                base
            }
        }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = fieldModifier,
        enabled = enabled,
        singleLine = true,
        isError = isError,
        label = { Text(text = label) },
        supportingText = supportingMessage?.let { message ->
            {
                Text(
                    text = message,
                    modifier = if (isError) {
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    } else {
                        Modifier
                    },
                )
            }
        },
        trailingIcon = if (isPassword && onTogglePasswordVisibility != null) {
            {
                IconButton(
                    onClick = onTogglePasswordVisibility,
                    enabled = enabled,
                ) {
                    Icon(
                        painter = if (passwordVisible) {
                            MediTrackIcons.VisibilityOff
                        } else {
                            MediTrackIcons.Visibility
                        },
                        contentDescription = stringResource(
                            if (passwordVisible) {
                                R.string.cd_hide_password
                            } else {
                                R.string.cd_show_password
                            },
                        ),
                    )
                }
            }
        } else {
            null
        },
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            capitalization = capitalization,
            autoCorrectEnabled = autoCorrectEnabled,
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction?.invoke() },
            onNext = { onImeAction?.invoke() },
            onGo = { onImeAction?.invoke() },
            onSend = { onImeAction?.invoke() },
        ),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            errorContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MediTrackTextFieldPreview() {
    MediTrackTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                MediTrackTextField(
                    value = "alex@example.com",
                    onValueChange = {},
                    label = "Email",
                    keyboardType = KeyboardType.Email,
                )
                MediTrackTextField(
                    value = "secret12",
                    onValueChange = {},
                    label = "Password",
                    helperText = "At least 6 characters",
                    isPassword = true,
                    passwordVisible = false,
                    onTogglePasswordVisibility = {},
                )
                MediTrackTextField(
                    value = "name@",
                    onValueChange = {},
                    label = "Email",
                    errorText = "Enter a valid email address",
                    keyboardType = KeyboardType.Email,
                )
            }
        }
    }
}
