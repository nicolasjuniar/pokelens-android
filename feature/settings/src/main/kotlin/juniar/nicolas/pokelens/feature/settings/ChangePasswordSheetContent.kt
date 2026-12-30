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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import juniar.nicolas.pokelens.core.designsystem.component.LoadingIndicator
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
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
        if (state.success) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(Spacing.xxl * 2),
                )
                Text(
                    text = stringResource(R.string.feature_settings_password_changed),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Button(onClick = { onIntent(ChangePasswordUiIntent.Done) }) {
                    Text(stringResource(R.string.feature_language_continue))
                }
            }
        } else {
            PasswordField(
                value = state.currentPassword,
                label = stringResource(R.string.feature_settings_current_password),
                visible = visible,
                onVisibleChange = { visible = it },
                onChange = { onIntent(ChangePasswordUiIntent.CurrentPasswordChanged(it)) },
            )
            PasswordField(
                value = state.newPassword,
                label = stringResource(R.string.feature_settings_new_password),
                visible = visible,
                onVisibleChange = { visible = it },
                onChange = { onIntent(ChangePasswordUiIntent.NewPasswordChanged(it)) },
            )
            PasswordField(
                value = state.confirmPassword,
                label = stringResource(R.string.feature_settings_confirm_new_password),
                visible = visible,
                onVisibleChange = { visible = it },
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { onIntent(ChangePasswordUiIntent.Submit) }),
                onChange = { onIntent(ChangePasswordUiIntent.ConfirmPasswordChanged(it)) },
            )
            val error = state.error
            if (error != null) {
                Text(
                    text = error.userMessage(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            if (state.isLoading) {
                LoadingIndicator()
            } else {
                Button(
                    onClick = { onIntent(ChangePasswordUiIntent.Submit) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(stringResource(R.string.feature_settings_change_password))
                }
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
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            TextButton(onClick = { onVisibleChange(!visible) }) {
                Text(
                    text = stringResource(
                        if (visible) authR.string.feature_auth_hide_password
                        else authR.string.feature_auth_show_password,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = keyboardActions,
    )
}
