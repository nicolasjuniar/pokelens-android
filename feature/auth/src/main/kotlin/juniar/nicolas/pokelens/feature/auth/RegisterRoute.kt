package juniar.nicolas.pokelens.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun RegisterRoute(
    onNavigateHome: () -> Unit,
    onNavigateLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: RegisterViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.uiEffect) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                RegisterUiEffect.NavigateHome -> onNavigateHome()
                RegisterUiEffect.NavigateLogin -> onNavigateLogin()
            }
        }
    }

    RegisterScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}
