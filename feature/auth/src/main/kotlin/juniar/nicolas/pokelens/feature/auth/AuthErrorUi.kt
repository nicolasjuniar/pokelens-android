package juniar.nicolas.pokelens.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import juniar.nicolas.pokelens.core.designsystem.userMessage
import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure

@Composable
fun AuthFailure.userMessage(): String = when (this) {
    is AuthFailure.Validation -> error.userMessage()
    is AuthFailure.Data -> error.userMessage()
}

@Composable
fun AuthError.userMessage(): String = when (this) {
    AuthError.EmptyName -> stringResource(R.string.feature_auth_error_empty_name)
    AuthError.EmptyUsername -> stringResource(R.string.feature_auth_error_empty_username)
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
