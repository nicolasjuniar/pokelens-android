# Feature template (verified against `:feature:pokemonlist`)

Copy these skeletons into `:feature:<name>/src/.../juniar/nicolas/pokelens/feature/<name>/`,
replace `<Name>` / `<name>`, then run `./gradlew :feature:<name>:testDebugUnitTest :app:compileDebugKotlin -q`
followed by `./gradlew check -q`. Do NOT invent new imports or patterns.

`build.gradle.kts` — no dependency block needed (`pokelens.android.feature` already provides core, paging, coil, serialization, Hilt, Kotest, Turbine, `:core:testing`):

```kotlin
plugins {
    alias(libs.plugins.pokelens.android.feature)
}

android {
    namespace = "juniar.nicolas.pokelens.feature.<name>"
}
```

## `<Name>Contract.kt`

```kotlin
package juniar.nicolas.pokelens.feature.<name>

import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.model.PokemonId

data class <Name>UiState(
    val isLoading: Boolean = false,
    val error: DataError? = null,
)

sealed interface <Name>UiIntent {
    data object Refresh : <Name>UiIntent
    data class PokemonClicked(val id: PokemonId) : <Name>UiIntent
}

sealed interface <Name>UiEffect {
    data class NavigateToDetail(val id: PokemonId) : <Name>UiEffect
    data class ShowMessage(val error: DataError) : <Name>UiEffect
}
```

## `<Name>ViewModel.kt`

```kotlin
package juniar.nicolas.pokelens.feature.<name>

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.domain.usecase.SetFavoriteUseCase
import juniar.nicolas.pokelens.core.model.PokemonId
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class <Name>ViewModel @Inject constructor(
    private val setFavoriteUseCase: SetFavoriteUseCase, // inject :core:domain interfaces/UseCases only
) : ViewModel() {
    private val _uiState = MutableStateFlow(<Name>UiState())
    val uiState: StateFlow<<Name>UiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<<Name>UiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<<Name>UiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: <Name>UiIntent) {
        when (intent) {
            <Name>UiIntent.Refresh -> _uiState.update { it.copy(isLoading = true) }
            is <Name>UiIntent.PokemonClicked -> emitEffect(<Name>UiEffect.NavigateToDetail(intent.id))
        }
    }

    private fun emitEffect(effect: <Name>UiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }
}
```

## `<Name>Route.kt`

```kotlin
package juniar.nicolas.pokelens.feature.<name>

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.feature.pokemonlist.format

@Composable
fun <Name>Route(onNavigateToDetail: (PokemonId) -> Unit, modifier: Modifier = Modifier) {
    val viewModel: <Name>ViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(viewModel.uiEffect) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEffect.collect { effect ->
                when (effect) {
                    is <Name>UiEffect.NavigateToDetail -> onNavigateToDetail(effect.id)
                    is <Name>UiEffect.ShowMessage -> {
                        snackbarHostState.showSnackbar(effect.error.format(context))
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        <Name>Screen(state = state, onIntent = viewModel::onIntent)
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}
```

## `<Name>Screen.kt` (stateless)

```kotlin
package juniar.nicolas.pokelens.feature.<name>

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <Name>Screen(
    state: <Name>UiState,
    onIntent: (<Name>UiIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier, topBar = { TopAppBar(title = { Text("<Name>") }) }) { padding ->
        // content uses padding; no business logic, only state in + intent out
    }
}
```

## `<Name>ViewModelTest.kt`

```kotlin
package juniar.nicolas.pokelens.feature.<name>

import app.cash.turbine.test
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import juniar.nicolas.pokelens.core.model.PokemonId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class <Name>ViewModelTest : StringSpec({
    val dispatcher = UnconfinedTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    "emits NavigateToDetail on PokemonClicked" {
        val viewModel = <Name>ViewModel()
        viewModel.onIntent(<Name>UiIntent.PokemonClicked(PokemonId(25)))
        viewModel.uiEffect.test {
            awaitItem() shouldBe <Name>UiEffect.NavigateToDetail(PokemonId(25))
            cancelAndIgnoreRemainingEvents()
        }
    }
})
```

## Paging list additions (only when the feature shows paginated Pokemon)

```kotlin
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey

// in ViewModel:
import androidx.paging.map as mapPagingData
val pokemonPagingData: Flow<PagingData<PokemonUiModel>> = repository.observePagedPokemon()
    .map { pagingData -> pagingData.mapPagingData(PokemonUiModel::fromDomain) }
    .cachedIn(viewModelScope)

// in Screen LazyColumn:
items(count = pagingItems.itemCount, key = pagingItems.itemKey { it.id.value }) { index ->
    val pokemon = pagingItems[index] ?: return@items
    PokemonRow(pokemon, /* ... */)
}
```
