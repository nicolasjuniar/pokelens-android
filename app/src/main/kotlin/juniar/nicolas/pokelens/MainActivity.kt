package juniar.nicolas.pokelens

import android.content.Context
import android.os.Bundle
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.core.view.WindowCompat
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.domain.repository.SettingsRepository
import juniar.nicolas.pokelens.di.AndroidLocaleController
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var localeController: AndroidLocaleController

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(earlyLocaleController?.wrappedContext(newBase) ?: newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        localeController.bind(this)
        localeController.seedFromStorage()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                settingsRepository.observeLanguageTag().collect { tag ->
                    if (tag != null) localeController.apply(tag)
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                settingsRepository.observeThemeMode().collect { mode ->
                    val dark = mode == AppThemeMode.DARK ||
                        (mode == AppThemeMode.SYSTEM &&
                            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                            Configuration.UI_MODE_NIGHT_YES)
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.isAppearanceLightStatusBars = !dark
                    controller.isAppearanceLightNavigationBars = !dark
                }
            }
        }
        setContent {
            PokeLensApp()
        }
    }

    override fun onDestroy() {
        localeController.unbind(this)
        super.onDestroy()
    }

    companion object {
        /**
         * Published by [PokeLensApplication.onCreate] because `attachBaseContext` runs
         * before Hilt can inject fields into this Activity.
         */
        var earlyLocaleController: AndroidLocaleController? = null
    }
}
