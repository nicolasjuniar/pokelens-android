package juniar.nicolas.pokelens.feature.pokemonlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.domain.usecase.SetFavoriteUseCase
import juniar.nicolas.pokelens.core.model.PokemonId
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    repository: PokemonRepository,
    authRepository: AuthRepository,
    private val setFavoriteUseCase: SetFavoriteUseCase,
) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = combine(
        repository.observeFavorites().map { pokemon ->
            pokemon.map(PokemonUiModel::fromDomain)
        },
        authRepository.observeCurrentUser().map { user -> user != null },
    ) { items, isLoggedIn -> FavoritesUiState(items = items, isLoggedIn = isLoggedIn) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MILLIS),
            initialValue = FavoritesUiState(),
        )

    private val _uiEffect = Channel<FavoritesUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<FavoritesUiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: FavoritesUiIntent) {
        when (intent) {
            is FavoritesUiIntent.PokemonClicked -> emitEffect(
                FavoritesUiEffect.NavigateToDetail(intent.id),
            )
            FavoritesUiIntent.LoginClicked -> emitEffect(FavoritesUiEffect.NavigateToLogin)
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

    private companion object {
        const val SUBSCRIPTION_TIMEOUT_MILLIS = 5_000L
    }
}
