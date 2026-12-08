import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kobweb.application)
    alias(libs.plugins.kotlin.power.assert)
    // KSP must come before the Kotest plugin: Kotest wires its symbol processor
    // (spec discovery for Kotlin/JS) into the kspJsTest configuration.
    // No version here: the Kobweb Gradle plugin already puts KSP 2.3.11 on the
    // build classpath, and a versioned request conflicts with it.
    id("com.google.devtools.ksp")
    alias(libs.plugins.kotest)
    alias(libs.plugins.datatable)
}

group = "de.nielsfalk.shredthebodden"
version = "0.1.0"

kobweb {
    app {
        index {
            description.set("Shred the Bodden")
        }
    }
}

// Data tables are declared in the jsTest sources only.
dataTableScanner {
    sourceSets = listOf("jsTest")
}

kotlin {
    configAsKobwebApplication("client")

    // Smoke tests run in Node via jsNodeTest; browser tests would need Chrome.
    js {
        nodejs()
        browser {
            testTask {
                enabled = false
            }
        }
    }

    sourceSets {
        jsMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.html.core)
            implementation(libs.kobweb.core)
            implementation(libs.kobweb.silk)
        }
        jsTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotest.framework.engine)
        }
    }
}

// The datatable plugin generates data classes from @Data tables in the sources;
// generation must happen before KSP and compilation of the jsTest sources.
tasks.matching { it.name == "kspTestKotlinJs" || it.name == "compileTestKotlinJs" }.configureEach {
    dependsOn("generateDataTables")
}

// kotlin.assert does not exist on Kotlin/JS, so power-assert transforms assertTrue instead.
@OptIn(ExperimentalKotlinGradlePluginApi::class)
powerAssert {
    functions = listOf("kotlin.test.assertTrue")
}
