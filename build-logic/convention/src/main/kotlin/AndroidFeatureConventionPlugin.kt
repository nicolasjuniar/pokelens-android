import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("pokelens.android.library")
        pluginManager.apply("pokelens.android.compose")
        pluginManager.apply("pokelens.android.hilt")

        dependencies {
            add("implementation", project(":core:common"))
            add("implementation", project(":core:model"))
            add("implementation", project(":core:domain"))
            add("testImplementation", project(":core:testing"))
        }
    }
}
