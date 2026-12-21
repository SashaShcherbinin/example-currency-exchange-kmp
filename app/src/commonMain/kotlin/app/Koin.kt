package app

import base.logger.di.loggerModule
import base.network.di.networkModule
import feature.home.di.featureHomeModule
import feature.splash.di.featureSplashModule
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(isDebug: Boolean, appDeclaration: KoinAppDeclaration = {}): Koin {
    return startKoin {
        appDeclaration()
        modules(
            loggerModule(),
            networkModule(isDebug),
            featureSplashModule(),
            featureHomeModule(),
        )
    }.koin
}
