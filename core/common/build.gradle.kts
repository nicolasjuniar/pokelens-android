plugins {
    alias(libs.plugins.pokelens.android.library)
}

android {
    namespace = "juniar.nicolas.pokelens.core.common"
}

dependencies {
    api(libs.kotlinx.coroutines.android)
}
