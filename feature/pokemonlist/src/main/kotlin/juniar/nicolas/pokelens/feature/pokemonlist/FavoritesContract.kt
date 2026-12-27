package juniar.nicolas.pokelens.feature.pokemonlist

import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.model.PokemonId

data class FavoritesUiState(
    val items: List<PokemonUiModel> = emptyList(),
)

sealed interface FavoritesUiIntent {
    data class ToggleFavorite(val id: PokemonId) : FavoritesUiIntent
    data class PokemonClicked(val id: PokemonId) : FavoritesUiIntent
}

sealed interface FavoritesUiEffect {
    data class NavigateToDetail(val id: PokemonId) : FavoritesUiEffect
    data class ShowMessage(val error: DataError) : FavoritesUiEffect
}
