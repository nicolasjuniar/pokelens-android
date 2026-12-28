package juniar.nicolas.pokelens.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.domain.repository.SettingsRepository
import juniar.nicolas.pokelens.core.domain.settings.LocaleController
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageSelectionViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val localeController: LocaleController,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LanguageSelectionUiState())
    val uiState: StateFlow<LanguageSelectionUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<LanguageSelectionUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<LanguageSelectionUiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: LanguageSelectionUiIntent) {
        when (intent) {
            is LanguageSelectionUiIntent.LanguageSelected -> _uiState.update {
                it.copy(selected = intent.language)
            }
            LanguageSelectionUiIntent.ConfirmClicked -> confirm()
        }
    }

    private fun confirm() {
        val tag = _uiState.value.selected.tag
        localeController.apply(tag)
        viewModelScope.launch {
            settingsRepository.setLanguageTag(tag)
            _uiEffect.send(LanguageSelectionUiEffect.NavigateNext(tag))
        }
    }
}
