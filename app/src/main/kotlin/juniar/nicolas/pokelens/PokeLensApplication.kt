package juniar.nicolas.pokelens

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import juniar.nicolas.pokelens.di.AndroidLocaleController
import javax.inject.Inject

@HiltAndroidApp
class PokeLensApplication : Application() {
    @Inject
    lateinit var localeController: AndroidLocaleController

    override fun onCreate() {
        super.onCreate()
        MainActivity.earlyLocaleController = localeController
    }
}
