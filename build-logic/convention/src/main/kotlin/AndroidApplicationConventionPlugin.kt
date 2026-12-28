import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.android")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        val jvmTargetVersion = version("jvmTarget")

        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(jvmTargetVersion.toInt()))
            }
        }

        extensions.configure<ApplicationExtension> {
            compileSdk = version("compileSdk").toInt()

            defaultConfig {
                minSdk = version("minSdk").toInt()
                targetSdk = version("targetSdk").toInt()
                versionCode = 1
                versionName = "0.1.0"
            }

            testOptions {
                unitTests.isIncludeAndroidResources = true
            }
        }

        extensions.configure<KotlinAndroidProjectExtension> {
            compilerOptions {
                jvmTarget.set(JvmTarget.fromTarget(jvmTargetVersion))
            }
        }

        dependencies {
            add("implementation", libs.findLibrary("kotlinx-coroutines-android").get())
            add("implementation", libs.findLibrary("androidx-appcompat").get())
            add("testImplementation", libs.findBundle("unit-testing").get())
        }

        tasks.withType<Test>().configureEach {
            if (name.contains("UnitTest")) useJUnitPlatform()
        }
    }
}
