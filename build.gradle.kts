import java.util.Properties

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.android.library) apply false
}

tasks.register("bumpVersion") {
    group = "versioning"
    description = "自动递增 version.properties 中的 VERSION_CODE"
    doLast {
        val versionPropsFile = rootProject.file("version.properties")
        if (!versionPropsFile.exists()) {
            throw GradleException("File not found: ${versionPropsFile.absolutePath}")
        }
        val versionProps = Properties()
        versionPropsFile.inputStream().use { fileInputStream ->
            versionProps.load(fileInputStream)
        }
        val currentCode = versionProps.getProperty("VERSION_CODE")?.toIntOrNull() ?: 0
        val codeBumped = currentCode + 1
        versionProps.setProperty("VERSION_CODE", codeBumped.toString())
        versionPropsFile.outputStream().use { fileOutputStream ->
            versionProps.store(fileOutputStream, "Auto-incremented VERSION_CODE")
        }
        println("VERSION_CODE updated: $currentCode -> $codeBumped")
    }
}
