@file:Suppress("UnstableApiUsage")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "example-currency-exchange-kmp"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":app")
include(":androidApp")
include(":core")

includeRecursive(dir = file("feature"), dirModuleName = ":feature")
includeRecursive(dir = file("base"), dirModuleName = ":base")

fun includeRecursive(dir: File, dirModuleName: String) {
    if (dir.isModule()) {
        include(dirModuleName)
        project(dirModuleName).projectDir = dir
    } else {
        dir.listFiles()
            ?.filter { it.isDirectory }
            ?.forEach { subDir ->
                includeRecursive(
                    dir = subDir,
                    dirModuleName = "$dirModuleName:${subDir.name}",
                )
            }
    }
}

fun File.isModule(): Boolean {
    return fileExists("build.gradle") || fileExists("build.gradle.kts")
}

fun File.fileExists(path: String): Boolean {
    return File(this, path).isFile
}
