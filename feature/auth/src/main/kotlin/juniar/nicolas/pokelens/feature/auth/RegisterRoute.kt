package juniar.nicolas.pokelens.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun RegisterRoute(
    onNavigateHome: () -> Unit,
    onNavigateLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: RegisterViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val successMessage = stringResource(R.string.feature_auth_register_success)
    val context = LocalContext.current

    LaunchedEffect(viewModel.uiEffect) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                RegisterUiEffect.NavigateHome -> onNavigateHome()
                RegisterUiEffect.NavigateLogin -> onNavigateLogin()
                RegisterUiEffect.ShowSuccess -> onMessage(successMessage)
                is RegisterUiEffect.ShowMessage -> onMessage(effect.error.message(context))
            }
        }
    }

    RegisterScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}
