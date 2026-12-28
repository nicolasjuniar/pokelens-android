plugins {
    alias(libs.plugins.pokelens.android.library)
    alias(libs.plugins.pokelens.android.hilt)
}

android {
    namespace = "juniar.nicolas.pokelens.core.data"
}

dependencies {
    api(projects.core.domain)
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.network)
    implementation(projects.core.database)
    implementation(libs.datastore.preferences)

    testImplementation(projects.core.testing)
}
