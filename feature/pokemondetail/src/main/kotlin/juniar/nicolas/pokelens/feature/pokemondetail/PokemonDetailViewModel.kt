package juniar.nicolas.pokelens.feature.pokemondetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.domain.usecase.SetFavoriteUseCase
import juniar.nicolas.pokelens.core.model.PokemonId
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PokemonDetailViewModel @Inject constructor(
    private val repository: PokemonRepository,
    authRepository: AuthRepository,
    private val setFavoriteUseCase: SetFavoriteUseCase,
) : ViewModel() {

    private val isLoggedIn = authRepository.observeCurrentUser().map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false,
        )

    private val _uiState = MutableStateFlow(PokemonDetailUiState())
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<PokemonDetailUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<PokemonDetailUiEffect> = _uiEffect.receiveAsFlow()

    private var currentId: PokemonId? = null

    init {
        viewModelScope.launch {
            repository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(isFavorite = currentId in ids) }
            }
        }
    }

    fun onIntent(intent: PokemonDetailUiIntent) {
        when (intent) {
            is PokemonDetailUiIntent.Load -> load(intent.id)
            PokemonDetailUiIntent.Refresh -> currentId?.let(::load)
            PokemonDetailUiIntent.ToggleFavorite -> toggleFavorite()
            PokemonDetailUiIntent.Back -> emitEffect(PokemonDetailUiEffect.NavigateBack)
        }
    }

    private fun load(id: PokemonId) {
        currentId = id
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.getPokemon(id)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        pokemon = PokemonDetailUiModel.fromDomain(result.data),
                        error = null,
                    )
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, error = result.error)
                }
            }
        }
    }

    private fun toggleFavorite() {
        if (!isLoggedIn.value) {
            emitEffect(PokemonDetailUiEffect.NavigateToLogin)
            return
        }
        val id = currentId ?: return
        val isFavorite = _uiState.value.isFavorite
        viewModelScope.launch {
            setFavoriteUseCase(id, !isFavorite).onFailure { error ->
                emitEffect(PokemonDetailUiEffect.ShowMessage(error))
            }
        }
    }

    private fun emitEffect(effect: PokemonDetailUiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }
}
