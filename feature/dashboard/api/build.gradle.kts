plugins {
    id(libs.plugins.app.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets.commonMain.dependencies {
        api(libs.compose.navigation3.runtime)
        implementation(libs.kotlinx.serialization.json)
    }
}
