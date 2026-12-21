package app

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

fun ComponentActivity.showApp() {
    setContent { App() }
}
