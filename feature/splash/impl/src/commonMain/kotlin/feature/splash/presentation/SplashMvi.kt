package feature.splash.presentation

import base.compose.mvi.Effect
import base.compose.mvi.Event
import base.compose.mvi.Intent
import base.compose.mvi.MviViewModel
import base.compose.mvi.Processor
import base.compose.mvi.Publisher
import base.compose.mvi.Reducer
import base.compose.mvi.State
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration.Companion.seconds

private val SPLASH_DURATION = 1.seconds

sealed interface SplashIntent : Intent {
    data object Init : SplashIntent
}

sealed interface SplashEffect : Effect {
    data object Ready : SplashEffect
}

sealed interface SplashEvent : Event {
    data object OpenHome : SplashEvent
}

data object SplashState : State

class SplashProcessor : Processor<SplashIntent, SplashEffect, SplashState> {
    override fun process(intent: SplashIntent, state: SplashState): Flow<SplashEffect> = when (intent) {
        SplashIntent.Init -> flow {
            delay(SPLASH_DURATION)
            emit(SplashEffect.Ready)
        }
    }
}

class SplashReducer : Reducer<SplashEffect, SplashState> {
    override fun reduce(effect: SplashEffect, state: SplashState): SplashState? = null
}

class SplashPublisher : Publisher<SplashEffect, SplashEvent> {
    override fun publish(effect: SplashEffect): SplashEvent = when (effect) {
        SplashEffect.Ready -> SplashEvent.OpenHome
    }
}

class SplashViewModel(
    processor: SplashProcessor,
    reducer: SplashReducer,
    publisher: SplashPublisher,
) : MviViewModel<SplashIntent, SplashEffect, SplashEvent, SplashState>(
    defaultState = SplashState,
    processor = processor,
    reducer = reducer,
    publisher = publisher,
) {
    init {
        process(SplashIntent.Init)
    }
}
