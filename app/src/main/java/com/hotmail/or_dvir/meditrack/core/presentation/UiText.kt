package com.hotmail.or_dvir.meditrack.core.presentation

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource

/**
 * Abstraction for UI text that may come from either a dynamic [String] or an Android string
 * resource, keeping ViewModels free of Android [Context] references.
 */
@Immutable
sealed interface UiText {
    data class DynamicString(val value: String) : UiText

    data class StringResource(
        @param:StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText {
        constructor(@StringRes id: Int, vararg args: Any) : this(id = id, args = args.toList())
    }
}

@Composable
fun UiText.asString(): String {
    return when (this) {
        is UiText.DynamicString -> value
        is UiText.StringResource -> {
            if (args.isEmpty()) {
                stringResource(id)
            } else {
                stringResource(id, *args.toTypedArray())
            }
        }
    }
}

fun UiText.asString(context: Context): String {
    return when (this) {
        is UiText.DynamicString -> value
        is UiText.StringResource -> {
            if (args.isEmpty()) {
                context.getString(id)
            } else {
                context.getString(id, *args.toTypedArray())
            }
        }
    }
}
