package juniar.nicolas.pokelens.feature.pokemondetail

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
import juniar.nicolas.pokelens.core.designsystem.format
import juniar.nicolas.pokelens.core.model.PokemonId

@Composable
fun PokemonDetailRoute(
    id: PokemonId,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: PokemonDetailViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(id) {
        viewModel.onIntent(PokemonDetailUiIntent.Load(id))
    }

    LaunchedEffect(viewModel.uiEffect) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEffect.collect { effect ->
                when (effect) {
                    PokemonDetailUiEffect.NavigateBack -> onNavigateBack()
                    PokemonDetailUiEffect.NavigateToLogin -> onNavigateToLogin()
                    is PokemonDetailUiEffect.ShowMessage -> {
                        snackbarHostState.showSnackbar(effect.error.format(context))
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PokemonDetailScreen(state = state, onIntent = viewModel::onIntent)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
