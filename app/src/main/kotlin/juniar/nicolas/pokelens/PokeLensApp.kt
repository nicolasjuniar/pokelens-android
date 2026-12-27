package juniar.nicolas.pokelens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.feature.pokemonlist.FavoritesRoute
import juniar.nicolas.pokelens.feature.pokemonlist.PokemonListRoute
import kotlinx.serialization.Serializable

@Serializable
sealed interface PokeLensDestination : NavKey {
    @Serializable
    data object PokemonList : PokeLensDestination

    @Serializable
    data object Favorites : PokeLensDestination

    @Serializable
    data class PokemonDetail(val id: Int) : PokeLensDestination
}

@Composable
fun PokeLensApp() {
    val backStack = rememberNavBackStack(PokeLensDestination.PokemonList)
    val currentDestination = backStack.lastOrNull()

    fun navigateToTab(destination: PokeLensDestination) {
        if (currentDestination == destination) return
        backStack.clear()
        backStack.add(destination)
    }

    Scaffold(
        bottomBar = {
            if (currentDestination !is PokeLensDestination.PokemonDetail) {
                PokeLensBottomBar(
                    selectedTab = if (currentDestination is PokeLensDestination.Favorites) 1 else 0,
                    onSelectTab = { index ->
                        navigateToTab(
                            if (index == 0) {
                                PokeLensDestination.PokemonList
                            } else {
                                PokeLensDestination.Favorites
                            },
                        )
                    },
                )
            }
        },
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = { key ->
                when (key) {
                    is PokeLensDestination.PokemonList -> NavEntry(key) {
                        PokemonListRoute(
                            onNavigateToDetail = { id: PokemonId ->
                                backStack.add(PokeLensDestination.PokemonDetail(id.value))
                            },
                        )
                    }
                    is PokeLensDestination.Favorites -> NavEntry(key) {
                        FavoritesRoute(
                            onNavigateToDetail = { id: PokemonId ->
                                backStack.add(PokeLensDestination.PokemonDetail(id.value))
                            },
                        )
                    }
                    is PokeLensDestination.PokemonDetail -> NavEntry(key) {
                        DetailPlaceholder(id = key.id, onBack = { backStack.removeLastOrNull() })
                    }
                    else -> NavEntry(key) {
                        Text(text = stringResource(R.string.unknown_destination))
                    }
                }
            },
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
private fun PokeLensBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onSelectTab(0) },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.List,
                    contentDescription = stringResource(R.string.nav_pokemon_list),
                )
            },
            label = { Text(text = stringResource(R.string.nav_pokemon_list)) },
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onSelectTab(1) },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = stringResource(R.string.nav_favorites),
                )
            },
            label = { Text(text = stringResource(R.string.nav_favorites)) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailPlaceholder(id: Int, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.detail_placeholder_title, id)) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(text = stringResource(R.string.detail_placeholder_back))
                    }
                },
            )
        },
    ) { padding ->
        Text(
            text = stringResource(R.string.detail_placeholder_body),
            modifier = Modifier.padding(padding).padding(16.dp),
        )
    }
}
