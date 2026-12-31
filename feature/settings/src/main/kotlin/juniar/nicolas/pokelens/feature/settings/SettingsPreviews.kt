package juniar.nicolas.pokelens.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.theme.PokeLensTheme
import juniar.nicolas.pokelens.core.domain.auth.AuthUser

@PreviewLightDark
@Composable
private fun SettingsGuestPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        SettingsScreen(
            state = SettingsUiState(language = AppLanguage.ENGLISH),
            onIntent = {},
            onOpenSheet = {},
            onLogoutClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SettingsLoggedInPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        SettingsScreen(
            state = SettingsUiState(
                language = AppLanguage.INDONESIAN,
                themeMode = AppThemeMode.DARK,
                user = AuthUser(id = 1, name = "Nicolas", username = "nicolas"),
            ),
            onIntent = {},
            onOpenSheet = {},
            onLogoutClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun LanguageSelectionPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        LanguageSelectionScreen(
            state = LanguageSelectionUiState(selected = AppLanguage.INDONESIAN),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun ChangePasswordEmptyPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        ChangePasswordSheetContent(state = ChangePasswordUiState(), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun ChangePasswordValidationPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        ChangePasswordSheetContent(
            state = ChangePasswordUiState(
                currentPassword = "secret123",
                newPassword = "abc",
                confirmPassword = "abd",
                currentTouched = true,
                newTouched = true,
                confirmTouched = true,
            ),
            onIntent = {},
        )
    }
}
