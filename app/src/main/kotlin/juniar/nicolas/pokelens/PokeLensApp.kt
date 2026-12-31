package juniar.nicolas.pokelens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import juniar.nicolas.pokelens.core.designsystem.theme.PokeLensTheme
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.feature.auth.LoginRoute
import juniar.nicolas.pokelens.feature.auth.RegisterRoute
import juniar.nicolas.pokelens.feature.auth.SplashRoute
import juniar.nicolas.pokelens.feature.pokemondetail.PokemonDetailRoute
import juniar.nicolas.pokelens.feature.pokemonlist.FavoritesRoute
import juniar.nicolas.pokelens.feature.pokemonlist.PokemonListRoute
import juniar.nicolas.pokelens.feature.settings.LanguageSelectionRoute
import juniar.nicolas.pokelens.feature.settings.SettingsRoute
import kotlinx.serialization.Serializable

@Serializable
sealed interface PokeLensDestination : NavKey {
    @Serializable
    data object Splash : PokeLensDestination

    @Serializable
    data object LanguageSelection : PokeLensDestination

    @Serializable
    data object Login : PokeLensDestination

    @Serializable
    data object Register : PokeLensDestination

    @Serializable
    data object PokemonList : PokeLensDestination

    @Serializable
    data object Favorites : PokeLensDestination

    @Serializable
    data object Settings : PokeLensDestination

    @Serializable
    data class PokemonDetail(val id: Int) : PokeLensDestination
}

@Composable
fun PokeLensApp() {
    val appViewModel: AppViewModel = hiltViewModel()
    val themeMode by appViewModel.themeMode.collectAsStateWithLifecycle()
    val message by appViewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            appViewModel.messageShown()
        }
    }

    PokeLensTheme(themeMode = themeMode) {
        val backStack = rememberNavBackStack(PokeLensDestination.Splash)
        val currentDestination = backStack.lastOrNull()

        fun replaceWith(destination: PokeLensDestination) {
            backStack.clear()
            backStack.add(destination)
        }

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (
                    currentDestination is PokeLensDestination.PokemonList ||
                    currentDestination is PokeLensDestination.Favorites ||
                    currentDestination is PokeLensDestination.Settings
                ) {
                    PokeLensBottomBar(
                        selectedTab = when (currentDestination) {
                            is PokeLensDestination.Favorites -> 1
                            is PokeLensDestination.Settings -> 2
                            else -> 0
                        },
                        onSelectTab = { index ->
                            replaceWith(
                                when (index) {
                                    0 -> PokeLensDestination.PokemonList
                                    1 -> PokeLensDestination.Favorites
                                    else -> PokeLensDestination.Settings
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
                        is PokeLensDestination.Splash -> NavEntry(key) {
                            SplashRoute(
                                onNavigateLanguageSelection = {
                                    replaceWith(PokeLensDestination.LanguageSelection)
                                },
                                onNavigateHome = { replaceWith(PokeLensDestination.PokemonList) },
                            )
                        }
                        is PokeLensDestination.LanguageSelection -> NavEntry(key) {
                            LanguageSelectionRoute(
                                onLanguageConfirmed = { replaceWith(PokeLensDestination.Splash) },
                            )
                        }
                        is PokeLensDestination.Login -> NavEntry(key) {
                            LoginRoute(
                                onNavigateHome = { replaceWith(PokeLensDestination.PokemonList) },
                                onNavigateRegister = { replaceWith(PokeLensDestination.Register) },
                                onNavigateBack = { backStack.removeLastOrNull() },
                                onMessage = appViewModel::showMessage,
                            )
                        }
                        is PokeLensDestination.Register -> NavEntry(key) {
                            RegisterRoute(
                                onNavigateHome = { replaceWith(PokeLensDestination.PokemonList) },
                                onNavigateLogin = { replaceWith(PokeLensDestination.Login) },
                                onNavigateBack = { backStack.removeLastOrNull() },
                                onMessage = appViewModel::showMessage,
                            )
                        }
                        is PokeLensDestination.PokemonList -> NavEntry(key) {
                            PokemonListRoute(
                                onNavigateToDetail = { id: PokemonId ->
                                    backStack.add(PokeLensDestination.PokemonDetail(id.value))
                                },
                                onNavigateToLogin = { backStack.add(PokeLensDestination.Login) },
                            )
                        }
                        is PokeLensDestination.Favorites -> NavEntry(key) {
                            FavoritesRoute(
                                onNavigateToDetail = { id: PokemonId ->
                                    backStack.add(PokeLensDestination.PokemonDetail(id.value))
                                },
                                onNavigateToLogin = { backStack.add(PokeLensDestination.Login) },
                            )
                        }
                        is PokeLensDestination.Settings -> NavEntry(key) {
                            SettingsRoute(
                                onNavigateLogin = { backStack.add(PokeLensDestination.Login) },
                                onMessage = appViewModel::showMessage,
                            )
                        }
                        is PokeLensDestination.PokemonDetail -> NavEntry(key) {
                            PokemonDetailRoute(
                                id = PokemonId(key.id),
                                onNavigateBack = { backStack.removeLastOrNull() },
                                onNavigateToLogin = { backStack.add(PokeLensDestination.Login) },
                            )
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
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.nav_favorites),
                )
            },
            label = { Text(text = stringResource(R.string.nav_favorites)) },
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onSelectTab(2) },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.nav_settings),
                )
            },
            label = { Text(text = stringResource(R.string.nav_settings)) },
        )
    }
}
