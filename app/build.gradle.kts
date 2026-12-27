plugins {
    alias(libs.plugins.pokelens.android.application)
    alias(libs.plugins.pokelens.android.compose)
    alias(libs.plugins.pokelens.android.hilt)
}

android {
    namespace = "juniar.nicolas.pokelens"
    defaultConfig {
        applicationId = "juniar.nicolas.pokelens"
    }
}

dependencies {
    implementation(projects.core.data)
    implementation(projects.feature.pokemonlist)
    implementation(projects.feature.pokemondetail)
}
