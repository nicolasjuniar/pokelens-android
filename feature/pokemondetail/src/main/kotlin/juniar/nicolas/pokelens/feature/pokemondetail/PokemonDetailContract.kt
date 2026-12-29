package juniar.nicolas.pokelens.feature.pokemondetail

import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.model.Pokemon
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonStat
import juniar.nicolas.pokelens.core.model.PokemonType

data class PokemonDetailUiModel(
    val id: PokemonId,
    val name: String,
    val spriteUrl: String?,
    val heightMeters: Float,
    val weightKg: Float,
    val types: List<PokemonType>,
    val stats: List<PokemonStat>,
    val abilities: List<String>,
) {
    val displayName: String
        get() = name.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase() else char.toString()
        }

    companion object {
        fun fromDomain(domain: Pokemon): PokemonDetailUiModel = PokemonDetailUiModel(
            id = domain.id,
            name = domain.name,
            spriteUrl = domain.spriteUrl,
            heightMeters = domain.heightMeters,
            weightKg = domain.weightKg,
            types = domain.types,
            stats = domain.stats,
            abilities = domain.abilities,
        )
    }
}

data class PokemonDetailUiState(
    val isLoading: Boolean = false,
    val pokemon: PokemonDetailUiModel? = null,
    val isFavorite: Boolean = false,
    val error: DataError? = null,
)

sealed interface PokemonDetailUiIntent {
    data class Load(val id: PokemonId) : PokemonDetailUiIntent
    data object Refresh : PokemonDetailUiIntent
    data object ToggleFavorite : PokemonDetailUiIntent
    data object Back : PokemonDetailUiIntent
}

sealed interface PokemonDetailUiEffect {
    data object NavigateBack : PokemonDetailUiEffect
    data object NavigateToLogin : PokemonDetailUiEffect
    data class ShowMessage(val error: DataError) : PokemonDetailUiEffect
}
