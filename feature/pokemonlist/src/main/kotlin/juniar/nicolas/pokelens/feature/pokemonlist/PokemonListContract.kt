package juniar.nicolas.pokelens.feature.pokemonlist

import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.model.Pokemon
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonType

data class PokemonUiModel(
    val id: PokemonId,
    val name: String,
    val spriteUrl: String?,
    val types: List<PokemonType>,
) {
    val displayName: String
        get() = name.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase() else char.toString()
        }

    companion object {
        fun fromDomain(domain: Pokemon): PokemonUiModel = PokemonUiModel(
            id = domain.id,
            name = domain.name,
            spriteUrl = domain.spriteUrl,
            types = domain.types,
        )
    }
}

data class PokemonListUiState(
    val favoriteIds: Set<PokemonId> = emptySet(),
)

sealed interface PokemonListUiIntent {
    data object Refresh : PokemonListUiIntent
    data class ToggleFavorite(val id: PokemonId) : PokemonListUiIntent
    data class PokemonClicked(val id: PokemonId) : PokemonListUiIntent
}

/** One-shot side effects; consumed once in `...Route`, never stored in `UiState`. */
sealed interface PokemonListUiEffect {
    data object RefreshPaging : PokemonListUiEffect
    data object NavigateToLogin : PokemonListUiEffect
    data class NavigateToDetail(val id: PokemonId) : PokemonListUiEffect
    data class ShowMessage(val error: DataError) : PokemonListUiEffect
}
