package juniar.nicolas.pokelens.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import juniar.nicolas.pokelens.core.designsystem.component.PrimaryButton
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.feature.auth.R as authR
import juniar.nicolas.pokelens.feature.auth.userMessage

/** Form body hosted inside a ModalBottomSheet from Settings. */
@Composable
fun ChangePasswordSheetContent(
    state: ChangePasswordUiState,
    onIntent: (ChangePasswordUiIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = Spacing.xl)
            .padding(bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = stringResource(R.string.feature_settings_change_password),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        PasswordField(
            value = state.currentPassword,
            label = stringResource(R.string.feature_settings_current_password),
            visible = visible,
            onVisibleChange = { visible = it },
            error = state.currentError,
            onChange = { onIntent(ChangePasswordUiIntent.CurrentPasswordChanged(it)) },
        )
        PasswordField(
            value = state.newPassword,
            label = stringResource(R.string.feature_settings_new_password),
            visible = visible,
            onVisibleChange = { visible = it },
            error = state.newError,
            onChange = { onIntent(ChangePasswordUiIntent.NewPasswordChanged(it)) },
        )
        PasswordField(
            value = state.confirmPassword,
            label = stringResource(R.string.feature_settings_confirm_new_password),
            visible = visible,
            onVisibleChange = { visible = it },
            error = state.confirmError,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { onIntent(ChangePasswordUiIntent.Submit) }),
            onChange = { onIntent(ChangePasswordUiIntent.ConfirmPasswordChanged(it)) },
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        PrimaryButton(
            text = stringResource(R.string.feature_settings_change_password),
            onClick = { onIntent(ChangePasswordUiIntent.Submit) },
            enabled = state.canSubmit,
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Spacing.xl),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text(stringResource(R.string.feature_settings_change_password))
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    label: String,
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    error: AuthError?,
    onChange: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        isError = error != null,
        supportingText = if (error != null) {
            { Text(text = error.userMessage(), color = MaterialTheme.colorScheme.error) }
        } else {
            null
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { onVisibleChange(!visible) }) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = stringResource(
                        if (visible) authR.string.feature_auth_hide_password
                        else authR.string.feature_auth_show_password,
                    ),
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = keyboardActions,
    )
}
