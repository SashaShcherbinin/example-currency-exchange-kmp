package base.compose.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule

@Stable
class Navigator(val backStack: NavBackStack<NavKey>) {

    fun navigate(route: NavKey, clearBackStack: Boolean = false) {
        backStack.add(route)
        if (clearBackStack) {
            repeat(backStack.size - 1) { backStack.removeAt(0) }
        }
    }

    fun popBackStack(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }
}

val LocalNavigator = staticCompositionLocalOf<Navigator> { error("Navigator is not provided") }

@Composable
fun rememberNavigator(startRoute: NavKey, serializersModule: SerializersModule): Navigator {
    val configuration = remember(serializersModule) {
        SavedStateConfiguration { this.serializersModule = serializersModule }
    }
    val backStack = rememberNavBackStack(configuration, startRoute)
    return remember(backStack) { Navigator(backStack) }
}
