plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false

    alias(libs.plugins.kover)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

subprojects {
    pluginManager.apply("org.jetbrains.kotlinx.kover")
}

ktlint {
    android.set(true)
    filter {
        exclude { element -> element.file.path.contains("/build/") }
    }
}

detekt {
    toolVersion = libs.versions.detekt.get()
    buildUponDefaultConfig = true
    config.from(files("config/detekt/detekt.yml"))
}

dependencies {
    kover(project(":app"))
    kover(project(":core:common"))
    kover(project(":core:model"))
    kover(project(":core:domain"))
    kover(project(":core:network"))
    kover(project(":core:database"))
    kover(project(":core:data"))
    kover(project(":core:testing"))
    kover(project(":feature:pokemonlist"))
    kover(project(":feature:pokemondetail"))
}

// Baseline measured after excluding generated Hilt/Room/Compose classes (~27% line coverage).
val minCoveragePercent = 25

kover {
    reports {
        filters {
            excludes {
                classes(
                    "*Dagger*",
                    "*Hilt*",
                    "*_Factory",
                    "*_Impl",
                    "*_MembersInjector",
                    "*.ComposableSingletons*",
                )
            }
        }
        total {
            xml { onCheck.set(true) }
            html { onCheck.set(true) }
        }
        verify {
            rule {
                minBound(minCoveragePercent)
            }
        }
    }
}
