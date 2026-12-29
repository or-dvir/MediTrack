package com.hotmail.or_dvir.meditrack.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hotmail.or_dvir.meditrack.R
import com.hotmail.or_dvir.meditrack.core.designsystem.icons.MediTrackIcons
import com.hotmail.or_dvir.meditrack.core.designsystem.theme.MediTrackTheme

/**
 * Shared Material 3 small top app bar for authentication, disclaimer, and deletion screens.
 *
 * When [onNavigationClick] is provided, [leadingIcon] renders inside a 48dp [IconButton].
 * When [onNavigationClick] is null and [leadingIcon] is provided (e.g. Disclaimer or Deletion),
 * a non-interactive 48dp icon slot keeps the title aligned consistently across screens.
 *
 * Uses [ExperimentalMaterial3Api] for Material 3 [TopAppBar] and [TopAppBarDefaults].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediTrackTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    leadingIcon: Painter? = MediTrackIcons.ArrowBack,
    navigationIconContentDescription: String? = stringResource(R.string.cd_back),
    onNavigationClick: (() -> Unit)? = null,
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            when {
                leadingIcon != null && onNavigationClick != null -> {
                    IconButton(onClick = onNavigationClick) {
                        Icon(
                            painter = leadingIcon,
                            contentDescription = navigationIconContentDescription,
                        )
                    }
                }
                leadingIcon != null -> {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = leadingIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
    )
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MediTrackTopAppBarPreview() {
    MediTrackTheme {
        Surface {
            Column {
                MediTrackTopAppBar(
                    title = "Register",
                    onNavigationClick = {},
                )
                MediTrackTopAppBar(
                    title = "Before you start",
                    leadingIcon = MediTrackIcons.ShieldAlert,
                    onNavigationClick = null,
                )
            }
        }
    }
}
