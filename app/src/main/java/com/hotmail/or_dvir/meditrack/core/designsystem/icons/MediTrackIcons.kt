package com.hotmail.or_dvir.meditrack.core.designsystem.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.hotmail.or_dvir.meditrack.R

/**
 * Centralized project vector icons loaded from drawable resources.
 */
object MediTrackIcons {
    val Logo: Painter
        @Composable get() = painterResource(R.drawable.ic_meditrack_logo)

    val ArrowBack: Painter
        @Composable get() = painterResource(R.drawable.ic_arrow_back)

    val Mail: Painter
        @Composable get() = painterResource(R.drawable.ic_mail)

    val Visibility: Painter
        @Composable get() = painterResource(R.drawable.ic_visibility)

    val VisibilityOff: Painter
        @Composable get() = painterResource(R.drawable.ic_visibility_off)

    val ShieldAlert: Painter
        @Composable get() = painterResource(R.drawable.ic_shield_alert)

    val Delete: Painter
        @Composable get() = painterResource(R.drawable.ic_delete)

    val Warning: Painter
        @Composable get() = painterResource(R.drawable.ic_warning)

    val Image: Painter
        @Composable get() = painterResource(R.drawable.ic_image)

    val Database: Painter
        @Composable get() = painterResource(R.drawable.ic_database)

    val Person: Painter
        @Composable get() = painterResource(R.drawable.ic_person)

    val Check: Painter
        @Composable get() = painterResource(R.drawable.ic_check)

    val Close: Painter
        @Composable get() = painterResource(R.drawable.ic_close)

    val Google: Painter
        @Composable get() = painterResource(R.drawable.ic_google)
}
