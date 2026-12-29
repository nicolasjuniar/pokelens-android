package juniar.nicolas.pokelens.feature.pokemonlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.map as mapPagingData
import androidx.paging.cachedIn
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PokemonListViewModel @Inject constructor(
    repository: PokemonRepository,
    authRepository: AuthRepository,
    private val setFavoriteUseCase: SetFavoriteUseCase,
) : ViewModel() {

    private val isLoggedIn = authRepository.observeCurrentUser().map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false,
        )

    val uiState: StateFlow<PokemonListUiState> = repository.observeFavoriteIds()
        .map { ids -> PokemonListUiState(favoriteIds = ids.toSet()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MILLIS),
            initialValue = PokemonListUiState(),
        )

    val pokemonPagingData: Flow<PagingData<PokemonUiModel>> = repository.observePagedPokemon()
        .map { pagingData -> pagingData.mapPagingData(PokemonUiModel::fromDomain) }
        .cachedIn(viewModelScope)


    private val _uiEffect = Channel<PokemonListUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<PokemonListUiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: PokemonListUiIntent) {
        when (intent) {
            PokemonListUiIntent.Refresh -> emitEffect(PokemonListUiEffect.RefreshPaging)
            is PokemonListUiIntent.PokemonClicked -> {
                emitEffect(PokemonListUiEffect.NavigateToDetail(intent.id))
            }
            is PokemonListUiIntent.ToggleFavorite -> toggleFavorite(intent.id)
        }
    }

    private fun toggleFavorite(id: PokemonId) {
        if (!isLoggedIn.value) {
            emitEffect(PokemonListUiEffect.NavigateToLogin)
            return
        }
        val currentlyFavorite = uiState.value.favoriteIds.contains(id)
        viewModelScope.launch {
            setFavoriteUseCase(id, !currentlyFavorite).onFailure { error ->
                emitEffect(PokemonListUiEffect.ShowMessage(error))
            }
        }
    }

    private fun emitEffect(effect: PokemonListUiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }

    companion object {
        private const val SUBSCRIPTION_TIMEOUT_MILLIS = 5_000L
    }
}
