package com.yapp.plus.feature.splash

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun waitsForRestorationAndPublishesItsResult() =
        runTest(dispatcher) {
            for (hasSession in listOf(true, false)) {
                val pending = CompletableDeferred<Boolean>()
                val viewModel = SplashViewModel(FakeSplashAuthRepository { pending.await() })
                runCurrent()
                assertNull(viewModel.uiState.value.hasStoredSession)
                pending.complete(hasSession)
                runCurrent()
                assertEquals(hasSession, viewModel.uiState.value.hasStoredSession)
            }
        }

    @Test
    fun failedRestorationStartsSignedOut() =
        runTest(dispatcher) {
            val viewModel = SplashViewModel(FakeSplashAuthRepository { error("Unavailable") })
            runCurrent()
            assertEquals(false, viewModel.uiState.value.hasStoredSession)
        }
}
