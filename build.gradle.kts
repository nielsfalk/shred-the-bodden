// Root build of Shred the Bodden.
// The module builds live in client/build.gradle.kts, server/build.gradle.kts,
// and shared/build.gradle.kts. Plugins are declared here with `apply false` so
// the Kotlin Gradle plugin is loaded once for the whole build (see KT-61225).
plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.power.assert) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kobweb.application) apply false
}

tasks.register("installHooks") {
    group = "git"
    description = "Installs the git hooks from scripts/git-hooks into .git/hooks"
    doLast {
        val gitDir = file(".git")
        if (!gitDir.exists()) {
            error("No .git directory found - run ./gradlew installHooks inside a git repository")
        }
        val hooksDir = File(gitDir, "hooks").apply { mkdirs() }
        val hooks = file("scripts/git-hooks").listFiles()?.sortedBy { it.name }.orEmpty()
        hooks.forEach { hook ->
            val target = File(hooksDir, hook.name)
            hook.copyTo(target, overwrite = true)
            target.setExecutable(true)
        }
        logger.lifecycle("Installed git hooks: ${hooks.joinToString { it.name }}")
    }
}
