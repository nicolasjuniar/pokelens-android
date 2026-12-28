package juniar.nicolas.pokelens.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LanguageSelectionRoute(
    onLanguageConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: LanguageSelectionViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.uiEffect) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is LanguageSelectionUiEffect.NavigateNext -> onLanguageConfirmed()
            }
        }
    }

    LanguageSelectionScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}
