package com.yapp.plus.feature.splash

import com.yapp.plus.domain.appversion.model.MinimumBuildPolicy
import com.yapp.plus.domain.auth.model.SessionAccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
                val viewModel =
                    SplashViewModel(FakeSplashAuthRepository { pending.await() }, FakeAppVersionRepository(), 8)
                runCurrent()
                assertNull(viewModel.uiState.value.hasStoredSession)
                pending.complete(hasSession)
                runCurrent()
                assertEquals(hasSession, viewModel.uiState.value.hasStoredSession)
            }
        }

    @Test
    fun failedRestorationRequiresReviewInsteadOfGrantingMemberAccess() =
        runTest(dispatcher) {
            val viewModel =
                SplashViewModel(FakeSplashAuthRepository { error("Unavailable") }, FakeAppVersionRepository(), 8)
            runCurrent()
            assertEquals(SessionAccess.Unavailable, viewModel.uiState.value.access)
        }

    @Test
    fun blocksSessionRestorationOnlyWhenInstalledBuildIsBelowMinimum() =
        runTest(dispatcher) {
            for (minimum in listOf(0L, 7L, 8L, 9L, Long.MAX_VALUE)) {
                var sessionReads = 0
                val auth =
                    FakeSplashAuthRepository {
                        sessionReads++
                        true
                    }
                val policy = FakeAppVersionRepository { MinimumBuildPolicy(minimum) }
                val viewModel = SplashViewModel(auth, policy, 8)
                runCurrent()
                val blocked = minimum > 8
                assertEquals(blocked, viewModel.uiState.value.isUpdateRequired)
                assertEquals(if (blocked) 0 else 1, sessionReads)
                assertEquals(if (blocked) null else true, viewModel.uiState.value.hasStoredSession)
            }
        }

    @Test
    fun waitsForPolicyBeforeRestoringEitherLoginOrMain() =
        runTest(dispatcher) {
            for (hasSession in listOf(true, false)) {
                var sessionReads = 0
                val pending = CompletableDeferred<MinimumBuildPolicy>()
                val auth =
                    FakeSplashAuthRepository {
                        sessionReads++
                        hasSession
                    }
                val viewModel = SplashViewModel(auth, FakeAppVersionRepository { pending.await() }, 8)
                runCurrent()
                assertNull(viewModel.uiState.value.hasStoredSession)
                assertEquals(0, sessionReads)
                pending.complete(MinimumBuildPolicy(0))
                runCurrent()
                assertEquals(hasSession, viewModel.uiState.value.hasStoredSession)
            }
        }

    @Test
    fun failedOrTimedOutPolicyAllowsEntryWithoutRequiringUpdate() =
        runTest(dispatcher) {
            for (policy in listOf(
                FakeAppVersionRepository { error("503") },
                FakeAppVersionRepository { awaitCancellation() },
            )) {
                val viewModel = SplashViewModel(FakeSplashAuthRepository { true }, policy, 8)
                runCurrent()
                advanceTimeBy(VERSION_CHECK_TIMEOUT_MS)
                runCurrent()
                assertFalse(viewModel.uiState.value.isUpdateRequired)
                assertEquals(true, viewModel.uiState.value.hasStoredSession)
            }
        }

    @Test
    fun cancellationDoesNotRestoreSessionOrPublishNavigation() =
        runTest(dispatcher) {
            var sessionRead = false
            val auth =
                FakeSplashAuthRepository {
                    sessionRead = true
                    true
                }
            val policy = FakeAppVersionRepository { throw CancellationException() }
            val viewModel = SplashViewModel(auth, policy, 8)
            runCurrent()
            assertFalse(sessionRead)
            assertNull(viewModel.uiState.value.hasStoredSession)
            assertFalse(viewModel.uiState.value.isUpdateRequired)
            assertTrue(viewModel.uiState.value == SplashUiState())
        }
}
