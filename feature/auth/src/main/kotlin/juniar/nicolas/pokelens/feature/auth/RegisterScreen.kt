package juniar.nicolas.pokelens.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import juniar.nicolas.pokelens.core.designsystem.component.LoadingIndicator
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onIntent: (RegisterUiIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.feature_auth_register_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(Spacing.xl))
            AuthTextField(
                value = state.name,
                label = stringResource(R.string.feature_auth_name),
                onValueChange = { onIntent(RegisterUiIntent.NameChanged(it)) },
            )
            AuthTextField(
                value = state.username,
                label = stringResource(R.string.feature_auth_username),
                onValueChange = { onIntent(RegisterUiIntent.UsernameChanged(it)) },
            )
            AuthTextField(
                value = state.password,
                label = stringResource(R.string.feature_auth_password),
                password = true,
                keyboardType = KeyboardType.Password,
                onValueChange = { onIntent(RegisterUiIntent.PasswordChanged(it)) },
            )
            AuthTextField(
                value = state.confirmPassword,
                label = stringResource(R.string.feature_auth_confirm_password),
                password = true,
                keyboardType = KeyboardType.Password,
                onValueChange = { onIntent(RegisterUiIntent.ConfirmPasswordChanged(it)) },
            )
            AuthErrorText(error = state.error)
            Spacer(modifier = Modifier.height(Spacing.md))
            if (state.isLoading) {
                LoadingIndicator()
            } else {
                Button(
                    onClick = { onIntent(RegisterUiIntent.Submit) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.feature_auth_register_button))
                }
                TextButton(onClick = { onIntent(RegisterUiIntent.LoginClicked) }) {
                    Text(text = stringResource(R.string.feature_auth_go_to_login))
                }
            }
        }
    }
}
