plugins {
    id(libs.plugins.app.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.network)
            implementation(libs.coroutines.core)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)

            implementation(projects.base.logger)
            implementation(projects.base.storage)
            implementation(projects.core)
            implementation(projects.feature.account.api)
            api(projects.feature.currency.api)
        }
        commonTest.dependencies {
            implementation(libs.bundles.test.common)
        }
    }
}
