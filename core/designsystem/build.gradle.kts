plugins {
    alias(libs.plugins.pokelens.android.library)
    alias(libs.plugins.pokelens.android.compose)
}

android {
    namespace = "juniar.nicolas.pokelens.core.designsystem"
}

dependencies {
    implementation(projects.core.common)
    implementation(libs.coil.compose)
}
