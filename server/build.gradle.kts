import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.power.assert)
    alias(libs.plugins.datatable)
}

group = "de.nielsfalk.shredthebodden"
version = "0.1.0"

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.cio)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.cors)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.hikaricp)
    implementation(libs.postgresql.driver)

    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.ktor.server.test.host)
}

// Data tables are declared in the test sources only.
dataTableScanner {
    sourceSets = listOf("test")
}

tasks.test {
    useJUnitPlatform()
}

// The datatable plugin generates data classes from @Data tables in the sources;
// generation must happen before compilation of the test sources.
tasks.matching { it.name == "compileTestKotlin" }.configureEach {
    dependsOn("generateDataTables")
}

tasks.register<JavaExec>("run") {
    group = "application"
    description = "Runs the Ktor server"
    mainClass.set("de.nielsfalk.shredthebodden.ApplicationKt")
    classpath = sourceSets.main.get().runtimeClasspath
}
