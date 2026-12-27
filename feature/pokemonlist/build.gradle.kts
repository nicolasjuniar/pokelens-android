plugins {
    alias(libs.plugins.pokelens.android.feature)
}

android {
    namespace = "juniar.nicolas.pokelens.feature.pokemonlist"
}

dependencies {
    implementation(libs.bundles.paging)
    implementation(libs.coil.compose)
}
