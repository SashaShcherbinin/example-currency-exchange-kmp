plugins {
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    android {
        androidResources {
            enable = true
        }
        namespace = project.path
            .removePrefix(":")
            .replace(":", ".")
        compileSdk {
            version = release(projectLibs.versionInt("android.compileSdk")) {
                minorApiLevel = projectLibs.versionInt("android.compileSdkMinor")
            }
        }
        minSdk = projectLibs.versionInt("android.minSdk")
        withHostTest { }
    }

    iosTargets()

    sourceSets {
        commonMain.dependencies {
            implementation(projectLibs.findLibrary("compose-mpp-animation").get())
            implementation(projectLibs.findLibrary("compose-mpp-foundation").get())
            implementation(projectLibs.findLibrary("compose-mpp-material3").get())
            implementation(projectLibs.findLibrary("compose-mpp-runtime").get())
            implementation(projectLibs.findLibrary("compose-mpp-ui").get())
            implementation(projectLibs.findLibrary("compose-mpp-ui-tooling-preview").get())
        }
    }
}
