plugins {
    alias(libs.plugins.pokelens.android.library)
}

android {
    namespace = "juniar.nicolas.pokelens.core.domain"
}

dependencies {
    api(projects.core.model)
    api(projects.core.common)
    api(libs.paging.runtime)
    api(libs.javax.inject)
}
