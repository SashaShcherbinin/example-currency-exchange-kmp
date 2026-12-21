package base.compose.mvi

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class MviViewModelTest {

    private sealed class TestIntent : Intent {
        data class Load(val value: Int) : TestIntent()
        data class Save(val value: Int) : TestIntent(), UninterruptibleIntent
    }

    private data class TestEffect(val value: Int) : Effect

    private data class TestState(val values: List<Int> = emptyList()) : State

    private object TestEvent : Event

    private val gates = mutableMapOf<Int, CompletableDeferred<Unit>>()

    private val processor = object : Processor<TestIntent, TestEffect, TestState> {
        override fun process(intent: TestIntent, state: TestState): Flow<TestEffect> = flow {
            val value = when (intent) {
                is TestIntent.Load -> intent.value
                is TestIntent.Save -> intent.value
            }
            gates.getOrPut(value) { CompletableDeferred() }.await()
            emit(TestEffect(value))
        }
    }

    private val reducer = object : Reducer<TestEffect, TestState> {
        override fun reduce(effect: TestEffect, state: TestState): TestState =
            state.copy(values = state.values + effect.value)
    }

    private fun viewModel() = MviViewModel<TestIntent, TestEffect, TestEvent, TestState>(
        defaultState = TestState(),
        processor = processor,
        reducer = reducer,
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cancelsTheRunningJobWhenARegularIntentOfTheSameClassRepeats() = runTest {
        val viewModel = viewModel()

        viewModel.process(TestIntent.Load(1))
        viewModel.process(TestIntent.Load(2))
        gates.getValue(1).complete(Unit)
        gates.getValue(2).complete(Unit)

        assertEquals(listOf(2), viewModel.state.value.values)
    }

    @Test
    fun keepsTheRunningJobWhenAnUninterruptibleIntentRepeats() = runTest {
        val viewModel = viewModel()

        viewModel.process(TestIntent.Save(1))
        viewModel.process(TestIntent.Save(2))
        gates.getValue(1).complete(Unit)

        assertEquals(listOf(1), viewModel.state.value.values)
        assertEquals(setOf(1), gates.keys)
    }

    @Test
    fun deliversAnEventOnceWhenItIsPublishedBeforeAnyoneCollects() = runTest {
        val viewModel = MviViewModel<TestIntent, TestEffect, TestEvent, TestState>(
            defaultState = TestState(),
            processor = processor,
            reducer = reducer,
            publisher = object : Publisher<TestEffect, TestEvent> {
                override fun publish(effect: TestEffect): TestEvent = TestEvent
            },
        )

        viewModel.process(TestIntent.Load(1))
        gates.getValue(1).complete(Unit)
        val firstCollector = viewModel.event.take(1).toList()
        val secondCollector = withTimeoutOrNull(100) { viewModel.event.first() }

        assertEquals(listOf(TestEvent), firstCollector)
        assertNull(secondCollector)
    }

    @Test
    fun runsAnUninterruptibleIntentAgainWhenThePreviousJobHasFinished() = runTest {
        val viewModel = viewModel()

        viewModel.process(TestIntent.Save(1))
        gates.getValue(1).complete(Unit)
        viewModel.process(TestIntent.Save(2))
        gates.getValue(2).complete(Unit)

        assertEquals(listOf(1, 2), viewModel.state.value.values)
    }
}
