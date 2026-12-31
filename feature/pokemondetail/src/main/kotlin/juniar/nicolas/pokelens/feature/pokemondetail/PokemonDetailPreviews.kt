package juniar.nicolas.pokelens.feature.pokemondetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.designsystem.theme.PokeLensTheme
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonStat
import juniar.nicolas.pokelens.core.model.PokemonType
import juniar.nicolas.pokelens.core.model.StatName

private val sampleDetail = PokemonDetailUiModel(
    id = PokemonId(6),
    name = "charizard",
    spriteUrl = null,
    heightMeters = 1.7f,
    weightKg = 90.5f,
    types = listOf(PokemonType.FIRE, PokemonType.FLYING),
    stats = listOf(
        PokemonStat(StatName.HP, 78),
        PokemonStat(StatName.ATTACK, 84),
        PokemonStat(StatName.SPEED, 100),
    ),
    abilities = listOf("blaze", "solar-power"),
)

@PreviewLightDark
@Composable
private fun DetailContentPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        PokemonDetailScreen(
            state = PokemonDetailUiState(pokemon = sampleDetail, isFavorite = true),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun DetailLoadingPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        PokemonDetailScreen(state = PokemonDetailUiState(isLoading = true), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun DetailErrorPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        PokemonDetailScreen(
            state = PokemonDetailUiState(error = DataError.Network),
            onIntent = {},
        )
    }
}
