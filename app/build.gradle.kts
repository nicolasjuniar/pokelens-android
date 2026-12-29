plugins {
    alias(libs.plugins.pokelens.android.application)
    alias(libs.plugins.pokelens.android.compose)
    alias(libs.plugins.pokelens.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "juniar.nicolas.pokelens"
    defaultConfig {
        applicationId = "juniar.nicolas.pokelens"
    }

    androidResources {
        generateLocaleConfig = true
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.feature.auth)
    implementation(projects.feature.settings)
    implementation(projects.feature.pokemonlist)
    implementation(projects.feature.pokemondetail)

    implementation(libs.bundles.paging)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.kotlinx.serialization.json)
}
