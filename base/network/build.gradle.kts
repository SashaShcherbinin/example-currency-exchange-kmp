plugins {
    id(libs.plugins.app.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.network)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)

            implementation(projects.base.logger)
            implementation(projects.core)
        }
        androidMain.dependencies {
            implementation(libs.android.ktor.client)
        }
        iosMain.dependencies {
            implementation(libs.ios.ktor.client)
        }
        commonTest.dependencies {
            implementation(libs.bundles.test.common)
            implementation(libs.ktor.client.mock)
        }
    }
}
