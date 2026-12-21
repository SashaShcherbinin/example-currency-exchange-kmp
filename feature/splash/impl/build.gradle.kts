plugins {
    id(libs.plugins.app.compose)
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(libs.coroutines.core)
        implementation(libs.koin.core)
        implementation(libs.koin.compose)

        implementation(projects.base.compose)
        implementation(projects.feature.splash.api)
        implementation(projects.feature.dashboard.api)
    }
}
