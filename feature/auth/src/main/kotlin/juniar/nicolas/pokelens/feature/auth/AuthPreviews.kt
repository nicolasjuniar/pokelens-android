package juniar.nicolas.pokelens.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.theme.PokeLensTheme

@PreviewLightDark
@Composable
private fun LoginEmptyPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        LoginScreen(state = LoginUiState(), onIntent = {}, onNavigateBack = {})
    }
}

@PreviewLightDark
@Composable
private fun LoginErrorPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        LoginScreen(
            state = LoginUiState(
                username = "",
                password = "secret123",
                usernameTouched = true,
                passwordTouched = true,
            ),
            onIntent = {},
            onNavigateBack = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun RegisterEmptyPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        RegisterScreen(state = RegisterUiState(), onIntent = {}, onNavigateBack = {})
    }
}

@PreviewLightDark
@Composable
private fun RegisterValidationPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        RegisterScreen(
            state = RegisterUiState(
                name = "Nicolas",
                username = "nicolas",
                password = "abc",
                confirmPassword = "abd",
                nameTouched = true,
                usernameTouched = true,
                passwordTouched = true,
                confirmTouched = true,
            ),
            onIntent = {},
            onNavigateBack = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun RegisterShortPasswordHintPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        RegisterScreen(
            state = RegisterUiState(
                name = "Nicolas",
                username = "nicolas",
                password = "abc",
                confirmPassword = "abc",
                passwordTouched = true,
            ),
            onIntent = {},
            onNavigateBack = {},
        )
    }
}
