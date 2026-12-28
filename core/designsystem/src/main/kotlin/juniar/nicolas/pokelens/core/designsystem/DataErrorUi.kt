package juniar.nicolas.pokelens.core.designsystem

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.designsystem.R

@StringRes
fun DataError.messageResId(): Int = when (this) {
    DataError.Network -> R.string.error_network
    is DataError.Http -> R.string.error_http
    DataError.Serialization -> R.string.error_serialization
    DataError.Offline -> R.string.error_offline
    is DataError.Unknown -> R.string.error_unknown
}

fun DataError.format(context: Context): String = when (this) {
    is DataError.Http -> context.getString(messageResId(), statusCode)
    else -> context.getString(messageResId())
}

@Composable
fun DataError.userMessage(): String = when (this) {
    is DataError.Http -> stringResource(messageResId(), statusCode)
    else -> stringResource(messageResId())
}
