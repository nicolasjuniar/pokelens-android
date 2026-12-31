package juniar.nicolas.pokelens.feature.pokemonlist

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.theme.PokeLensTheme
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonType
import kotlinx.coroutines.flow.flowOf

private val samplePokemon = listOf(
    PokemonUiModel(PokemonId(1), "bulbasaur", null, listOf(PokemonType.GRASS, PokemonType.POISON)),
    PokemonUiModel(PokemonId(4), "charmander", null, listOf(PokemonType.FIRE)),
    PokemonUiModel(PokemonId(7), "squirtle", null, listOf(PokemonType.WATER)),
)

@PreviewLightDark
@Composable
private fun PokemonListContentPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        val pagingItems = flowOf(PagingData.from(samplePokemon)).collectAsLazyPagingItems()
        PokemonListScreen(
            pagingItems = pagingItems,
            state = PokemonListUiState(favoriteIds = setOf(PokemonId(4))),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun FavoritesGuestPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        FavoritesScreen(state = FavoritesUiState(isLoggedIn = false), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun FavoritesEmptyPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        FavoritesScreen(state = FavoritesUiState(isLoggedIn = true), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun FavoritesContentPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        FavoritesScreen(
            state = FavoritesUiState(items = samplePokemon, isLoggedIn = true),
            onIntent = {},
        )
    }
}
