package juniar.nicolas.pokelens.feature.pokemonlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey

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
                title = { Text(text = stringResource(R.string.feature_pokemon_list_title)) },
                actions = {
                    IconButton(onClick = { onIntent(PokemonListUiIntent.Refresh) }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.feature_pokemon_refresh),
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            contentPadding = padding,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(
                count = pagingItems.itemCount,
                key = pagingItems.itemKey { pokemon -> pokemon.id.value },
            ) { index ->
                val pokemon = pagingItems[index] ?: return@items
                PokemonRow(
                    pokemon = pokemon,
                    isFavorite = state.favoriteIds.contains(pokemon.id),
                    onPokemonClick = { onIntent(PokemonListUiIntent.PokemonClicked(it)) },
                    onToggleFavorite = { onIntent(PokemonListUiIntent.ToggleFavorite(it)) },
                )
                HorizontalDivider()
            }

            when (val refresh = pagingItems.loadState.refresh) {
                is LoadState.Loading -> item { LoadingRow() }
                is LoadState.Error -> item { ErrorRow(onRetry = { pagingItems.retry() }) }
                is LoadState.NotLoading -> Unit
            }

            when (val append = pagingItems.loadState.append) {
                is LoadState.Loading -> item { LoadingRow() }
                is LoadState.Error -> item { ErrorRow(onRetry = { pagingItems.retry() }) }
                is LoadState.NotLoading -> {
                    if (append.endOfPaginationReached && pagingItems.itemCount == 0) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = stringResource(R.string.feature_pokemon_empty))
                            }
                        }
                    } else if (append.endOfPaginationReached && pagingItems.itemCount > 0) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.feature_pokemon_end_of_list),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = stringResource(R.string.feature_pokemon_loading))
    }
}

@Composable
private fun ErrorRow(onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.error_load_page),
            style = MaterialTheme.typography.bodySmall,
        )
        TextButton(onClick = onRetry) {
            Text(text = stringResource(R.string.feature_pokemon_retry))
        }
    }
}
