plugins {
    id(libs.plugins.app.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.coroutines.core)
            implementation(libs.koin.core)

            implementation(projects.core)
            api(projects.feature.account.api)
        }
        commonTest.dependencies {
            implementation(libs.bundles.test.common)
        }
    }
}
