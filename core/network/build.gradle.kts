plugins {
    alias(libs.plugins.pokelens.android.library)
    alias(libs.plugins.pokelens.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "juniar.nicolas.pokelens.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "POKEAPI_BASE_URL", "\"https://pokeapi.co/\"")
    }
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)

    api(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)
}
