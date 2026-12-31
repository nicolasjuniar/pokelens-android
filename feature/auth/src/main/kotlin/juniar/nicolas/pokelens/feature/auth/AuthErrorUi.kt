package juniar.nicolas.pokelens.feature.auth

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import juniar.nicolas.pokelens.core.designsystem.format
import juniar.nicolas.pokelens.core.designsystem.userMessage as dataUserMessage
import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure

fun AuthFailure.message(context: Context): String = when (this) {
    is AuthFailure.Validation -> when (error) {
        AuthError.EmptyName -> context.getString(R.string.feature_auth_error_empty_name)
        AuthError.EmptyUsername -> context.getString(R.string.feature_auth_error_empty_username)
        AuthError.EmptyPassword -> context.getString(R.string.feature_auth_error_empty_password)
        is AuthError.PasswordTooShort -> context.getString(
            R.string.feature_auth_error_password_short,
            (error as AuthError.PasswordTooShort).minLength,
        )
        AuthError.PasswordMismatch -> context.getString(R.string.feature_auth_error_password_mismatch)
        AuthError.UsernameTaken -> context.getString(R.string.feature_auth_error_username_taken)
        AuthError.InvalidCredentials -> context.getString(R.string.feature_auth_error_invalid_credentials)
        AuthError.CurrentPasswordWrong -> context.getString(R.string.feature_auth_error_current_password_wrong)
        AuthError.NewPasswordSameAsCurrent -> context.getString(R.string.feature_auth_error_same_password)
    }
    is AuthFailure.Data -> error.format(context)
}

@Composable
fun AuthError.userMessage(): String = when (this) {
    AuthError.EmptyName -> stringResource(R.string.feature_auth_error_empty_name)
    AuthError.EmptyUsername -> stringResource(R.string.feature_auth_error_empty_username)
    AuthError.EmptyPassword -> stringResource(R.string.feature_auth_error_empty_password)
    is AuthError.PasswordTooShort -> stringResource(
        R.string.feature_auth_error_password_short,
        minLength,
    )
    AuthError.PasswordMismatch -> stringResource(R.string.feature_auth_error_password_mismatch)
    AuthError.UsernameTaken -> stringResource(R.string.feature_auth_error_username_taken)
    AuthError.InvalidCredentials -> stringResource(R.string.feature_auth_error_invalid_credentials)
    AuthError.CurrentPasswordWrong -> stringResource(R.string.feature_auth_error_current_password_wrong)
    AuthError.NewPasswordSameAsCurrent -> stringResource(R.string.feature_auth_error_same_password)
}

@Composable
fun AuthFailure.userMessage(): String = when (this) {
    is AuthFailure.Validation -> error.userMessage()
    is AuthFailure.Data -> error.dataUserMessage()
}
