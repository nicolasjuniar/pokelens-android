package juniar.nicolas.pokelens.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import androidx.compose.foundation.background
import juniar.nicolas.pokelens.core.designsystem.component.ImageThumbnail
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onIntent: (SettingsUiIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.feature_settings_title)) })
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Spacing.lg)
                .verticalScroll(rememberScrollState()),
        ) {
            SectionTitle(stringResource(R.string.feature_settings_language))
            AppLanguage.entries.forEach { language ->
                RadioRow(
                    label = language.displayName,
                    selected = state.language == language,
                    onClick = { onIntent(SettingsUiIntent.LanguageSelected(language)) },
                )
            }
            HorizontalDivider()
            Spacer(modifier = Modifier.height(Spacing.md))
            SectionTitle(stringResource(R.string.feature_settings_theme))
            AppThemeMode.entries.forEach { mode ->
                RadioRow(
                    label = themeLabel(mode),
                    selected = state.themeMode == mode,
                    onClick = { onIntent(SettingsUiIntent.ThemeSelected(mode)) },
                )
            }
            HorizontalDivider()
            Spacer(modifier = Modifier.height(Spacing.md))
            SectionTitle(stringResource(R.string.feature_settings_account))
            val user = state.user
            if (user == null) {
                Text(
                    text = stringResource(R.string.feature_settings_guest_message),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(Spacing.md))
                Button(onClick = { onIntent(SettingsUiIntent.LoginClicked) }) {
                    Text(text = stringResource(R.string.feature_settings_login_button))
                }
            } else {
                ImageThumbnail(
                    imageUrl = state.profileImageUrl,
                    contentDescription = stringResource(R.string.feature_settings_profile_photo),
                    modifier = Modifier
                        .size(Spacing.xxl * 3)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
                Spacer(modifier = Modifier.height(Spacing.md))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedButton(onClick = { onIntent(SettingsUiIntent.CameraRequested) }) {
                        Text(text = stringResource(R.string.feature_settings_take_photo))
                    }
                    OutlinedButton(onClick = { onIntent(SettingsUiIntent.GalleryRequested) }) {
                        Text(text = stringResource(R.string.feature_settings_pick_gallery))
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.md))
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.feature_settings_signed_in_as, user.username),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(Spacing.md))
                TextButton(onClick = { onIntent(SettingsUiIntent.ChangePasswordClicked) }) {
                    Text(text = stringResource(R.string.feature_settings_change_password))
                }
                TextButton(onClick = { onIntent(SettingsUiIntent.LogoutClicked) }) {
                    Text(text = stringResource(R.string.feature_settings_logout))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.height(Spacing.sm))
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun themeLabel(mode: AppThemeMode): String = when (mode) {
    AppThemeMode.SYSTEM -> stringResource(R.string.feature_settings_theme_system)
    AppThemeMode.LIGHT -> stringResource(R.string.feature_settings_theme_light)
    AppThemeMode.DARK -> stringResource(R.string.feature_settings_theme_dark)
}
