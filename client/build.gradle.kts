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
            faviconPath.set("/favicon.png")
        }
    }
}

// Data tables are declared in the jsTest sources only.
dataTableScanner {
    sourceSets = listOf("jsTest")
}

val imageExtensions = setOf("jpg", "png")

// The gallery reads this manifest at runtime. Keeping it generated means the
// image list cannot drift from the full-size image resources. Images with
// transparency are png, all others jpg; the thumbnail always has the same
// file extension as its full-size image.
val generateImageManifest by tasks.registering {
    group = "build"
    description = "Generates images.json for the gallery from the full-size image resources"

    val fullSizeDir = layout.projectDirectory.dir("src/jsMain/resources/public/images/full")
    val manifestDir = layout.buildDirectory.dir("generated/image-manifest")

    inputs.dir(fullSizeDir)
    outputs.dir(manifestDir)

    doLast {
        val files = fullSizeDir.asFile
            .listFiles { file -> file.isFile && file.extension.lowercase() in imageExtensions }
            ?.sortedBy { it.name }
            .orEmpty()

        val entries = files.joinToString(",\n") { file ->
            val name = file.nameWithoutExtension
            val extension = file.extension.lowercase()
            val escaped = name.replace("\\", "\\\\").replace("\"", "\\\"")
            """    {"name":"$escaped","thumbnail":"/images/thumbnail/$escaped.$extension","full":"/images/full/$escaped.$extension"}"""
        }

        // "public" because Kobweb serves the contents of public/ from the site root.
        manifestDir.get().file("public/images.json").asFile.apply {
            parentFile.mkdirs()
            writeText("{\n  \"images\": [\n$entries\n  ]\n}\n")
        }
    }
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
        jsMain {
            resources.srcDir(layout.buildDirectory.dir("generated/image-manifest"))
            dependencies {
                implementation(project(":shared"))
                implementation(libs.compose.runtime)
                implementation(libs.compose.html.core)
                implementation(libs.kobweb.core)
                implementation(libs.kobweb.silk)
            }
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

tasks.matching { it.name == "jsProcessResources" }.configureEach {
    dependsOn(generateImageManifest)
}

// kotlin.assert does not exist on Kotlin/JS, so power-assert transforms assertTrue instead.
@OptIn(ExperimentalKotlinGradlePluginApi::class)
powerAssert {
    functions = listOf("kotlin.test.assertTrue")
}
