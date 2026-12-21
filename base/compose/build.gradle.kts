plugins {
    id(libs.plugins.app.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.compose.navigation3.runtime)
            api(libs.compose.navigation3.ui)
            api(libs.lifecycle.viewmodel)
            implementation(libs.lifecycle.viewmodel.navigation3)
            implementation(libs.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.bundles.test.common)
        }
    }
}
