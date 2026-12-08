import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.power.assert)
}

group = "de.nielsfalk.shredthebodden"
version = "0.1.0"

kotlin {
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }
    js {
        browser {
            testTask {
                // Smoke tests run in Node via jsNodeTest; browser tests would need Chrome.
                enabled = false
            }
        }
        nodejs()
    }

    sourceSets {
        commonMain.dependencies {
            // api so client and server get the serialization runtime for the shared models
            api(libs.kotlinx.serialization.json)
        }
    }
}

// kotlin.assert does not exist on Kotlin/JS, so power-assert transforms assertTrue instead.
@OptIn(ExperimentalKotlinGradlePluginApi::class)
powerAssert {
    functions = listOf("kotlin.test.assertTrue")
}
