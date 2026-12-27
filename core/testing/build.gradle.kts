plugins {
    alias(libs.plugins.pokelens.android.library)
}

android {
    namespace = "juniar.nicolas.pokelens.core.testing"
}

dependencies {
    api(projects.core.model)
    api(projects.core.common)
    api(projects.core.domain)
    api(libs.bundles.unit.testing)
}
