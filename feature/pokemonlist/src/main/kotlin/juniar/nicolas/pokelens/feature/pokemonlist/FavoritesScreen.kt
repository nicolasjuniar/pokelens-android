package juniar.nicolas.pokelens.feature.pokemonlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import juniar.nicolas.pokelens.core.designsystem.component.EmptyStateView
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    state: FavoritesUiState,
    onIntent: (FavoritesUiIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.feature_pokemon_favorites_title)) },
            )
        },
    ) { padding ->
        if (!state.isLoggedIn) {
            EmptyStateView(
                title = stringResource(R.string.feature_pokemon_favorites_login_required),
                icon = Icons.Outlined.Lock,
                actionLabel = stringResource(R.string.feature_pokemon_favorites_login_button),
                onAction = { onIntent(FavoritesUiIntent.LoginClicked) },
                modifier = Modifier.padding(padding).fillMaxWidth(),
            )
        } else if (state.items.isEmpty()) {
            EmptyStateView(
                title = stringResource(R.string.feature_pokemon_favorites_empty),
                icon = Icons.Outlined.FavoriteBorder,
                modifier = Modifier.padding(padding).fillMaxWidth(),
            )
        } else {
            LazyColumn(
                contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(
                    items = state.items,
                    key = { pokemon -> pokemon.id.value },
                ) { pokemon ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.lg),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        PokemonRow(
                            pokemon = pokemon,
                            isFavorite = true,
                            onPokemonClick = { onIntent(FavoritesUiIntent.PokemonClicked(it)) },
                            onToggleFavorite = { onIntent(FavoritesUiIntent.ToggleFavorite(it)) },
                        )
                    }
                }
            }
        }
    }
}
