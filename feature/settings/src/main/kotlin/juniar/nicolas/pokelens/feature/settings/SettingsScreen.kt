package juniar.nicolas.pokelens.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.component.ImageThumbnail
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onIntent: (SettingsUiIntent) -> Unit,
    onOpenSheet: (SettingsSheet) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.feature_settings_title)) })
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            ProfileHero(state = state, onIntent = onIntent, onOpenSheet = onOpenSheet)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = Spacing.xs),
            ) {
                SettingsMenuRow(
                    icon = Icons.Outlined.Language,
                    title = stringResource(R.string.feature_settings_language),
                    value = state.language.displayName,
                    onClick = { onOpenSheet(SettingsSheet.LANGUAGE) },
                )
                HorizontalDivider(modifier = Modifier.padding(start = Spacing.xxl * 2))
                SettingsMenuRow(
                    icon = Icons.Outlined.Brightness6,
                    title = stringResource(R.string.feature_settings_theme),
                    value = themeLabel(state.themeMode),
                    onClick = { onOpenSheet(SettingsSheet.THEME) },
                )
                if (state.user != null) {
                    HorizontalDivider(modifier = Modifier.padding(start = Spacing.xxl * 2))
                    SettingsMenuRow(
                        icon = Icons.Outlined.VpnKey,
                        title = stringResource(R.string.feature_settings_change_password),
                        onClick = { onOpenSheet(SettingsSheet.CHANGE_PASSWORD) },
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = Spacing.xxl * 2))
                    SettingsMenuRow(
                        icon = Icons.AutoMirrored.Outlined.ExitToApp,
                        title = stringResource(R.string.feature_settings_logout),
                        tint = MaterialTheme.colorScheme.error,
                        onClick = { onIntent(SettingsUiIntent.LogoutClicked) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
        }
    }
}

@Composable
private fun ProfileHero(
    state: SettingsUiState,
    onIntent: (SettingsUiIntent) -> Unit,
    onOpenSheet: (SettingsSheet) -> Unit,
) {
    val user = state.user
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(Spacing.xxl * 4 + Spacing.lg)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(enabled = user != null) { onOpenSheet(SettingsSheet.PHOTO) },
                contentAlignment = Alignment.Center,
            ) {
                if (user != null) {
                    ImageThumbnail(
                        imageUrl = state.profileImageUrl,
                        contentDescription = stringResource(R.string.feature_settings_profile_photo),
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Spacing.xxl * 2),
                    )
                }
                if (user != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(Spacing.xxl + Spacing.md)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = stringResource(R.string.feature_settings_take_photo),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(Spacing.lg),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(Spacing.md))
            Text(
                text = user?.name ?: stringResource(R.string.feature_settings_guest_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (user != null) {
                Text(
                    text = stringResource(R.string.feature_settings_signed_in_as, user.username),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            } else {
                Spacer(modifier = Modifier.height(Spacing.sm))
                Text(
                    text = stringResource(R.string.feature_settings_guest_message),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
                Spacer(modifier = Modifier.height(Spacing.md))
                Button(
                    onClick = { onIntent(SettingsUiIntent.LoginClicked) },
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(Spacing.lg))
                    Spacer(modifier = Modifier.size(Spacing.sm))
                    Text(stringResource(R.string.feature_settings_login_button))
                }
            }
        }
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(Spacing.xxl * 2)
                .clip(MaterialTheme.shapes.small)
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(Spacing.xl))
        }
        Spacer(modifier = Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
            if (value != null) {
                Text(
                    value,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun themeLabel(mode: AppThemeMode): String = when (mode) {
    AppThemeMode.SYSTEM -> stringResource(R.string.feature_settings_theme_system)
    AppThemeMode.LIGHT -> stringResource(R.string.feature_settings_theme_light)
    AppThemeMode.DARK -> stringResource(R.string.feature_settings_theme_dark)
}
