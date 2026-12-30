package juniar.nicolas.pokelens.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CatchingPokemon
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import juniar.nicolas.pokelens.core.designsystem.component.LoadingIndicator
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onIntent: (RegisterUiIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.CatchingPokemon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(Spacing.xxl * 3),
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        Text(
            text = stringResource(R.string.feature_auth_register_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.height(Spacing.xl))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                AuthTextField(
                    value = state.name,
                    label = stringResource(R.string.feature_auth_name),
                    leadingIcon = Icons.Outlined.Person,
                    onValueChange = { onIntent(RegisterUiIntent.NameChanged(it)) },
                )
                AuthTextField(
                    value = state.username,
                    label = stringResource(R.string.feature_auth_username),
                    leadingIcon = Icons.Outlined.Person,
                    onValueChange = { onIntent(RegisterUiIntent.UsernameChanged(it)) },
                )
                AuthTextField(
                    value = state.password,
                    label = stringResource(R.string.feature_auth_password),
                    password = true,
                    passwordVisible = passwordVisible,
                    onPasswordVisibilityChange = { passwordVisible = it },
                    keyboardType = KeyboardType.Password,
                    leadingIcon = Icons.Outlined.Lock,
                    onValueChange = { onIntent(RegisterUiIntent.PasswordChanged(it)) },
                )
                AuthTextField(
                    value = state.confirmPassword,
                    label = stringResource(R.string.feature_auth_confirm_password),
                    password = true,
                    passwordVisible = passwordVisible,
                    onPasswordVisibilityChange = { passwordVisible = it },
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { onIntent(RegisterUiIntent.Submit) }),
                    leadingIcon = Icons.Outlined.Lock,
                    onValueChange = { onIntent(RegisterUiIntent.ConfirmPasswordChanged(it)) },
                )
                AuthErrorText(error = state.error)
                Spacer(modifier = Modifier.height(Spacing.sm))
                if (state.isLoading) {
                    LoadingIndicator()
                } else {
                    Button(
                        onClick = { onIntent(RegisterUiIntent.Submit) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text(text = stringResource(R.string.feature_auth_register_button))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(Spacing.md))
        TextButton(onClick = { onIntent(RegisterUiIntent.LoginClicked) }) {
            Text(text = stringResource(R.string.feature_auth_go_to_login))
        }
    }
}
