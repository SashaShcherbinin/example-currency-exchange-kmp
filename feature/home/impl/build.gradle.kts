plugins {
    id(libs.plugins.app.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.network)
            implementation(libs.coroutines.core)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.kotlinx.serialization.json)

            implementation(projects.base.compose)
            implementation(projects.base.logger)
            implementation(projects.core)
            implementation(projects.feature.home.api)
        }
        commonTest.dependencies {
            implementation(libs.bundles.test.common)
        }
    }
}
