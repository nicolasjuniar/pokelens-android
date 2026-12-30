package juniar.nicolas.pokelens.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.component.EmptyStateView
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
            TopAppBar(
                title = { Text(text = stringResource(R.string.feature_settings_title)) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Spacing.lg)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            SettingsCard(title = stringResource(R.string.feature_settings_language)) {
                AppLanguage.entries.forEach { language ->
                    RadioRow(
                        label = language.displayName,
                        selected = state.language == language,
                        onClick = { onIntent(SettingsUiIntent.LanguageSelected(language)) },
                    )
                }
            }

            SettingsCard(title = stringResource(R.string.feature_settings_theme)) {
                AppThemeMode.entries.forEach { mode ->
                    RadioRow(
                        label = themeLabel(mode),
                        selected = state.themeMode == mode,
                        onClick = { onIntent(SettingsUiIntent.ThemeSelected(mode)) },
                    )
                }
            }

            SettingsCard(title = stringResource(R.string.feature_settings_account)) {
                val user = state.user
                if (user == null) {
                    EmptyStateView(
                        title = stringResource(R.string.feature_settings_guest_message),
                        icon = Icons.Outlined.Person,
                        actionLabel = stringResource(R.string.feature_settings_login_button),
                        onAction = { onIntent(SettingsUiIntent.LoginClicked) },
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ImageThumbnail(
                            imageUrl = state.profileImageUrl,
                            contentDescription = stringResource(R.string.feature_settings_profile_photo),
                            modifier = Modifier
                                .size(Spacing.xxl * 3 + Spacing.lg)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                        )
                        Spacer(modifier = Modifier.height(Spacing.md))
                        OutlinedButton(
                            onClick = { onIntent(SettingsUiIntent.CameraRequested) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(text = stringResource(R.string.feature_settings_take_photo))
                        }
                        OutlinedButton(
                            onClick = { onIntent(SettingsUiIntent.GalleryRequested) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(text = stringResource(R.string.feature_settings_pick_gallery))
                        }
                        Spacer(modifier = Modifier.height(Spacing.lg))
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.feature_settings_signed_in_as, user.username),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.md))
                        TextButton(onClick = { onIntent(SettingsUiIntent.ChangePasswordClicked) }) {
                            Text(text = stringResource(R.string.feature_settings_change_password))
                        }
                        TextButton(onClick = { onIntent(SettingsUiIntent.LogoutClicked) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ExitToApp,
                                contentDescription = null,
                                modifier = Modifier.size(Spacing.lg),
                            )
                            Spacer(modifier = Modifier.size(Spacing.sm))
                            Text(
                                text = stringResource(R.string.feature_settings_logout),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(Spacing.lg),
                )
                Spacer(modifier = Modifier.size(Spacing.sm))
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            Column(content = content)
        }
    }
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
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
