plugins {
    alias(libs.plugins.pokelens.android.library)
    alias(libs.plugins.pokelens.android.compose)
}

android {
    namespace = "juniar.nicolas.pokelens.core.shared"
}

dependencies {
    api(projects.core.model)
    api(projects.core.designsystem)
}
