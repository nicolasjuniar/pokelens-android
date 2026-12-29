plugins {
    alias(libs.plugins.pokelens.android.feature)
}

android {
    namespace = "juniar.nicolas.pokelens.feature.settings"
}

dependencies {
    implementation(projects.feature.auth)
    implementation(libs.bundles.camerax)
}
