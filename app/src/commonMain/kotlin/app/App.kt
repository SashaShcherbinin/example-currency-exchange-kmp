package app

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import base.compose.navigation.NavHost
import base.compose.navigation.rememberNavigator
import base.compose.theme.AppTheme
import feature.home.domain.navigation.NavHome
import feature.home.presentation.HomeScreen
import feature.splash.domain.navigation.NavSplash
import feature.splash.presentation.SplashScreen
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

private val navKeys = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(NavSplash::class, NavSplash.serializer())
        subclass(NavHome::class, NavHome.serializer())
    }
}

@Composable
fun App() {
    AppTheme {
        val navigator = rememberNavigator(startRoute = NavSplash, serializersModule = navKeys)
        NavHost(navigator) {
            entry<NavSplash> { SplashScreen() }
            entry<NavHome> { HomeScreen() }
        }
    }
}
