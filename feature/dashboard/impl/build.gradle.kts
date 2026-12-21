plugins {
    id(libs.plugins.app.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.coroutines.core)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)

            implementation(projects.base.compose)
            implementation(projects.base.logger)
            implementation(projects.core)
            implementation(projects.feature.account.api)
            implementation(projects.feature.currency.api)
            implementation(projects.feature.dashboard.api)
            implementation(projects.feature.home.api)
        }
        commonTest.dependencies {
            implementation(libs.bundles.test.common)
        }
    }
}
