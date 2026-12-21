package app

import android.app.Application
import kmp.currency.exchange.BuildConfig
import org.koin.android.ext.koin.androidContext

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(isDebug = BuildConfig.DEBUG) {
            androidContext(this@MainApplication)
        }
    }
}
