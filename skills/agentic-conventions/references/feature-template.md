# Generic feature template (Jetpack Compose + MVI + Hilt)

Copy into `<feature:module>/src/main/kotlin/<root.package>/feature/<name>/`, replace `<Name>`/`<name>`, then run the project's fast compile/test loop followed by full check. Do not invent new imports or patterns.

`build.gradle.kts` — keep minimal; shared deps come from the project's feature convention plugin:
```kotlin
plugins {
    alias(libs.plugins.<feature-convention-plugin>)
}

android {
    namespace = "<root.package>.feature.<name>"
}
```

## `<Name>Contract.kt`
```kotlin
package <root.package>.feature.<name>

import <root.package>.core.common.DataError
import <root.package>.core.model.<DomainId>

data class <Name>UiState(val isLoading: Boolean = false, val error: DataError? = null)

sealed interface <Name>UiIntent {
    data object Refresh : <Name>UiIntent
    data class ItemClicked(val id: <DomainId>) : <Name>UiIntent
}

sealed interface <Name>UiEffect {
    data class NavigateToDetail(val id: <DomainId>) : <Name>UiEffect
    data class ShowMessage(val error: DataError) : <Name>UiEffect
}
```

## `<Name>ViewModel.kt`
```kotlin
package <root.package>.feature.<name>

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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
    // inject interfaces / UseCases from the domain module only
) : ViewModel() {
    private val _uiState = MutableStateFlow(<Name>UiState())
    val uiState: StateFlow<<Name>UiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<<Name>UiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<<Name>UiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: <Name>UiIntent) {
        when (intent) {
            <Name>UiIntent.Refresh -> _uiState.update { it.copy(isLoading = true) }
            is <Name>UiIntent.ItemClicked -> emitEffect(<Name>UiEffect.NavigateToDetail(intent.id))
        }
    }

    private fun emitEffect(effect: <Name>UiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }
}
```

## `<Name>Route.kt`
```kotlin
package <root.package>.feature.<name>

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

@Composable
fun <Name>Route(onNavigateToDetail: (<DomainId>) -> Unit, modifier: Modifier = Modifier) {
    val viewModel: <Name>ViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(viewModel.uiEffect) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEffect.collect { effect ->
                when (effect) {
                    is <Name>UiEffect.NavigateToDetail -> onNavigateToDetail(effect.id)
                    is <Name>UiEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.error.userMessage())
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
package <root.package>.feature.<name>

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
        // content uses padding; state in + intent out, no business logic
    }
}
```

## `<Name>ViewModelTest.kt`
```kotlin
package <root.package>.feature.<name>

import app.cash.turbine.test
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class <Name>ViewModelTest : StringSpec({
    val dispatcher = UnconfinedTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    "emits NavigateToDetail on ItemClicked" {
        val viewModel = <Name>ViewModel()
        viewModel.onIntent(<Name>UiIntent.ItemClicked(<DomainId>(1)))
        viewModel.uiEffect.test {
            awaitItem() shouldBe <Name>UiEffect.NavigateToDetail(<DomainId>(1))
            cancelAndIgnoreRemainingEvents()
        }
    }
})
```

## Paging list additions (optional)
```kotlin
import androidx.paging.map as mapPagingData
import androidx.paging.compose.itemKey

// ViewModel:
val pagedItems: Flow<PagingData<<UiModel>>> = repository.observePagedItems()
    .map { pagingData -> pagingData.mapPagingData(<UiModel>::fromDomain) }
    .cachedIn(viewModelScope)

// Screen LazyColumn:
items(count = pagingItems.itemCount, key = pagingItems.itemKey { it.id }) { index ->
    val item = pagingItems[index] ?: return@items
    // render item
}
```
