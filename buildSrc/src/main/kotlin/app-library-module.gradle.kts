plugins {
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlin.multiplatform")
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
}
