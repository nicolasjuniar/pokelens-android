package juniar.nicolas.pokelens.feature.pokemonlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CatchingPokemon
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import juniar.nicolas.pokelens.core.designsystem.R as dsR
import juniar.nicolas.pokelens.core.designsystem.component.EmptyStateView
import juniar.nicolas.pokelens.core.designsystem.component.LoadingIndicator
import juniar.nicolas.pokelens.core.designsystem.component.RetryMessage
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import juniar.nicolas.pokelens.core.shared.PokemonListRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    pagingItems: LazyPagingItems<PokemonUiModel>,
    state: PokemonListUiState,
    onIntent: (PokemonListUiIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.feature_pokemon_list_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Rounded.CatchingPokemon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = Spacing.lg),
                    )
                },
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = pagingItems.loadState.refresh is LoadState.Loading &&
                pagingItems.itemCount > 0,
            onRefresh = { pagingItems.refresh() },
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    count = pagingItems.itemCount,
                    key = pagingItems.itemKey { it.id.value },
                ) { index ->
                    val pokemon = pagingItems[index] ?: return@items
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        shape = MaterialTheme.shapes.medium,
                        elevation = CardDefaults.cardElevation(defaultElevation = Spacing.xs),
                    ) {
                        PokemonListRow(
                            id = pokemon.id,
                            name = pokemon.displayName,
                            spriteUrl = pokemon.spriteUrl,
                            types = pokemon.types,
                            isFavorite = state.favoriteIds.contains(pokemon.id),
                            spriteDescription = stringResource(
                                R.string.feature_pokemon_sprite,
                                pokemon.displayName,
                            ),
                            favoriteDescription = stringResource(
                                if (state.favoriteIds.contains(pokemon.id)) {
                                    R.string.feature_pokemon_remove_favorite
                                } else {
                                    R.string.feature_pokemon_add_favorite
                                },
                            ),
                            onClick = { onIntent(PokemonListUiIntent.PokemonClicked(it)) },
                            onToggleFavorite = { onIntent(PokemonListUiIntent.ToggleFavorite(it)) },
                        )
                    }
                }

                when (pagingItems.loadState.refresh) {
                    is LoadState.Loading -> if (pagingItems.itemCount == 0) {
                        item { LoadingIndicator() }
                    }
                    is LoadState.Error -> item {
                        RetryMessage(
                            message = stringResource(dsR.string.error_load_content),
                            onRetry = { pagingItems.retry() },
                        )
                    }
                    is LoadState.NotLoading -> Unit
                }
                when (val append = pagingItems.loadState.append) {
                    is LoadState.Loading -> item { LoadingIndicator() }
                    is LoadState.Error -> item {
                        RetryMessage(
                            message = stringResource(dsR.string.error_load_content),
                            onRetry = { pagingItems.retry() },
                        )
                    }
                    is LoadState.NotLoading -> {
                        if (append.endOfPaginationReached && pagingItems.itemCount == 0) {
                            item {
                                EmptyStateView(
                                    title = stringResource(R.string.feature_pokemon_empty),
                                    icon = Icons.Outlined.Search,
                                )
                            }
                        } else if (append.endOfPaginationReached && pagingItems.itemCount > 0) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(Spacing.xl),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    HorizontalDivider()
                                    Text(
                                        text = stringResource(R.string.feature_pokemon_end_of_list),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(Spacing.sm),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
