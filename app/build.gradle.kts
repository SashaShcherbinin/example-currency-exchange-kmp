plugins {
    id(libs.plugins.app.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    iosTargets().forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core)
            implementation(projects.base.compose)
            implementation(projects.base.logger)
            implementation(projects.base.network)
            implementation(projects.feature.splash.api)
            implementation(projects.feature.splash.impl)
            implementation(projects.feature.home.api)
            implementation(projects.feature.home.impl)
            implementation(projects.feature.account.impl)
            implementation(projects.feature.currency.impl)
            implementation(projects.feature.dashboard.api)
            implementation(projects.feature.dashboard.impl)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.android.compose.activity)
        }
    }
}
