package juniar.nicolas.pokelens.feature.settings

import juniar.nicolas.pokelens.core.common.AppLanguage

data class LanguageSelectionUiState(
    val selected: AppLanguage = AppLanguage.ENGLISH,
)

sealed interface LanguageSelectionUiIntent {
    data class LanguageSelected(val language: AppLanguage) : LanguageSelectionUiIntent
    data object ConfirmClicked : LanguageSelectionUiIntent
}

sealed interface LanguageSelectionUiEffect {
    data class NavigateNext(val tag: String) : LanguageSelectionUiEffect
}
