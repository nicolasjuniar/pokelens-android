package juniar.nicolas.pokelens.feature.pokemonlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.domain.usecase.SetFavoriteUseCase
import juniar.nicolas.pokelens.core.model.PokemonId
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    repository: PokemonRepository,
    private val setFavoriteUseCase: SetFavoriteUseCase,
) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = repository.observeFavorites()
        .map { pokemon -> FavoritesUiState(items = pokemon.map(PokemonUiModel::fromDomain)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MILLIS),
            initialValue = FavoritesUiState(),
        )

    private val _uiEffect = Channel<FavoritesUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<FavoritesUiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: FavoritesUiIntent) {
        when (intent) {
            is FavoritesUiIntent.PokemonClicked -> {
                emitEffect(FavoritesUiEffect.NavigateToDetail(intent.id))
            }
            is FavoritesUiIntent.ToggleFavorite -> removeFavorite(intent.id)
        }
    }

    private fun removeFavorite(id: PokemonId) {
        viewModelScope.launch {
            setFavoriteUseCase(id, false).onFailure { error ->
                emitEffect(FavoritesUiEffect.ShowMessage(error))
            }
        }
    }

    private fun emitEffect(effect: FavoritesUiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }

    companion object {
        private const val SUBSCRIPTION_TIMEOUT_MILLIS = 5_000L
    }
}
