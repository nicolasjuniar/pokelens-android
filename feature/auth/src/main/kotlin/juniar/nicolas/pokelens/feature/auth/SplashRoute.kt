package juniar.nicolas.pokelens.feature.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import juniar.nicolas.pokelens.core.designsystem.component.LoadingIndicator

@Composable
fun SplashRoute(
    onNavigateLanguageSelection: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SplashViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        viewModel.checkSession()
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                SplashUiEffect.NavigateToLanguageSelection -> onNavigateLanguageSelection()
                SplashUiEffect.NavigateHome -> onNavigateHome()
                SplashUiEffect.NavigateLogin -> onNavigateLogin()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.feature_auth_app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            LoadingIndicator()
        }
    }
}
