package juniar.nicolas.pokelens.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CatchingPokemon
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import juniar.nicolas.pokelens.core.designsystem.component.PrimaryButton
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onIntent: (RegisterUiIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.feature_auth_back),
                        )
                    }
                },
                title = {},
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.lg),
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
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(Spacing.xl))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(Spacing.xl),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    AuthTextField(
                        value = state.name,
                        label = stringResource(R.string.feature_auth_name),
                        leadingIcon = Icons.Outlined.Person,
                        error = state.nameError,
                        onValueChange = { onIntent(RegisterUiIntent.NameChanged(it)) },
                    )
                    AuthTextField(
                        value = state.username,
                        label = stringResource(R.string.feature_auth_username),
                        leadingIcon = Icons.Outlined.Person,
                        error = state.usernameError,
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
                        error = state.passwordError,
                        onValueChange = { onIntent(RegisterUiIntent.PasswordChanged(it)) },
                    )
                    AuthTextField(
                        value = state.confirmPassword,
                        label = stringResource(R.string.feature_auth_confirm_password),
                        password = true,
                        passwordVisible = passwordVisible,
                        onPasswordVisibilityChange = { passwordVisible = it },
                        keyboardType = KeyboardType.Password,
                        leadingIcon = Icons.Outlined.Lock,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = { onIntent(RegisterUiIntent.Submit) }),
                        error = state.confirmPasswordError,
                        onValueChange = { onIntent(RegisterUiIntent.ConfirmPasswordChanged(it)) },
                    )
                    Spacer(modifier = Modifier.height(Spacing.sm))
                    PrimaryButton(
                        text = stringResource(R.string.feature_auth_register_button),
                        onClick = { onIntent(RegisterUiIntent.Submit) },
                        enabled = state.canSubmit,
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(Spacing.xl),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text(stringResource(R.string.feature_auth_register_button))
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
}
