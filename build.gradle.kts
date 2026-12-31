plugins {
    base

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
    kover(project(":core:designsystem"))
    kover(project(":core:testing"))
    kover(project(":feature:auth"))
    kover(project(":feature:settings"))
    kover(project(":feature:pokemonlist"))
    kover(project(":feature:pokemondetail"))
}

// Root has no AGP plugin, so wire merged Kover reports + gate explicitly into `check`.
tasks.named("check") {
    dependsOn(":koverVerify", ":koverHtmlReport", ":koverXmlReport")
}

// Only unit-testable code counts toward coverage & the HTML report.
val excludedFromUnitTestCoverage =
    listOf(
        // Generated code (case-sensitive: covers lowercase hilt/dagger packages + nested _Impl$ classes)
        "*Dagger*",
        "*Hilt*",
        "*hilt_aggregated_deps*",
        "*.hilt_aggregated_deps.*",
        "*.dagger.*",
        "*.hilt.*",
        "*_HiltComponents*",
        "*_Factory",
        "*_Impl*",
        "*_MembersInjector",
        "*_Factory$*",
        "*.ComposableSingletons*",
        "*.BuildConfig*",
        "*DefaultImpls",
        // Android / Compose / DI glue (Kotlin file facades end in Kt)
        "*Activity",
        "*MainActivity*",
        "*AppViewModel",
        "*Application",
        "*AppKt*",
        "*Destination*",
        "*RouteKt*",
        "*ScreenKt*",
        "*RowKt*",
        "*.di.*",
        "*Module",
        "*DataErrorUi*",
        "*ThemeKt*",
        "*ColorKt*",
        "*TypeKt*",
        "*SpacingKt*",
        "juniar.nicolas.pokelens.core.designsystem.theme.Spacing",
        "*ShapeKt*",
        "*LoadingIndicatorKt*",
        "*RetryMessageKt*",
        "*ImageThumbnailKt*",
        "juniar.nicolas.pokelens.core.designsystem.component.*",
        "*AuthFieldsKt*",
        "*AuthErrorUi*",
        "*LoginScreenKt*",
        "*RegisterScreenKt*",
        "*ProfileScreenKt*",
        "*SettingsScreenKt*",
        "*ChangePasswordSheetContentKt*",
        "*PreviewsKt",
        "juniar.nicolas.pokelens.feature.settings.SettingsSheet",
        "juniar.nicolas.pokelens.feature.settings.SheetOption",
        "*LanguageSelectionScreenKt*",
        "*AppModule*",
        "*AndroidLocaleController*",
        "*DataStoreSettingsRepository*",
        "*SplashRouteKt*",
        "*UiEffect$*",
        "*UiIntent$*",
        "*AuthError$*",
        "*AuthFailure$*",
        "*emitEffect$*",
        "*DataStoreSessionStorage*",
        "*InternalProfileImageStorage*",
        // Pure data holders (no logic; covered via their mappers)
        "*Dto",
        "*Dto$*",
        "*Entity",
        "*Entity$*",
        "*PokemonSummary",
        "juniar.nicolas.pokelens.core.domain.repository.PokemonRepository",
        "*DataError$*",
        "*DefaultDispatcherProvider",
        "*TestDispatcherProvider",
        "juniar.nicolas.pokelens.core.database.PokeLensDatabase",
        "*observePagedPokemon$2$1",
        "*pokemonPagingData$1$1",
    )

// Measured coverage of testable classes only: 29.7% -> gate at 25%, raise as tests grow.
val minCoveragePercent = 25

kover {
    reports {
        filters {
            excludes {
                classes(*excludedFromUnitTestCoverage.toTypedArray())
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
