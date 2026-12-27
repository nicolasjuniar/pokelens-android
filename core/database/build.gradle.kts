plugins {
    alias(libs.plugins.pokelens.android.library)
    alias(libs.plugins.pokelens.android.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "juniar.nicolas.pokelens.core.database"
}

dependencies {
    implementation(projects.core.model)

    api(libs.room.runtime)
    api(libs.room.ktx)
    ksp(libs.room.compiler)
}
