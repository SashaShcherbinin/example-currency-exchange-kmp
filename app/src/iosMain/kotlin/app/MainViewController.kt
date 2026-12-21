@file:Suppress("FunctionName")
@file:OptIn(ExperimentalNativeApi::class)

package app

import androidx.compose.ui.window.ComposeUIViewController
import kotlin.experimental.ExperimentalNativeApi

fun InitApp() {
    initKoin(isDebug = Platform.isDebugBinary)
}

fun MainViewController() = ComposeUIViewController { App() }
