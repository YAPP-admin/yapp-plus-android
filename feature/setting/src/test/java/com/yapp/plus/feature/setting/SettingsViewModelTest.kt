package com.yapp.plus.feature.setting

import androidx.lifecycle.viewModelScope
import com.yapp.plus.domain.auth.model.AuthOperationResult
import com.yapp.plus.domain.auth.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val viewModels = mutableListOf<SettingsViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        viewModels.forEach { it.viewModelScope.cancel() }
        Dispatchers.resetMain()
    }

    @Test
    fun logoutWaitsForSuccessAndBlocksDuplicateOrCompetingRequests() =
        runTest(dispatcher) {
            val pending = CompletableDeferred<AuthOperationResult>()
            val repository = FakeSettingsAuthRepository().apply { logoutOperation = { pending.await() } }
            val viewModel = createViewModel(repository)
            runCurrent()

            viewModel.logout()
            assertState(viewModel, SettingsSessionState.LoggingOut)
            viewModel.logout()
            viewModel.withdraw()
            runCurrent()
            assertEquals(1, repository.logoutRequestCount)
            assertEquals(0, repository.withdrawalRequestCount)

            pending.complete(AuthOperationResult.Success)
            runCurrent()
            assertState(viewModel, SettingsSessionState.SignedOut)
            viewModel.onSignOutHandled()
            assertState(viewModel, SettingsSessionState.Idle)
        }

    @Test
    fun withdrawalWaitsForSuccessAndBlocksDuplicateOrCompetingRequests() =
        runTest(dispatcher) {
            val pending = CompletableDeferred<AuthOperationResult>()
            val repository =
                FakeSettingsAuthRepository().apply { withdrawalOperation = { pending.await() } }
            val viewModel = createViewModel(repository)
            runCurrent()

            viewModel.withdraw()
            assertState(viewModel, SettingsSessionState.Withdrawing)
            viewModel.withdraw()
            viewModel.logout()
            runCurrent()
            assertEquals(1, repository.withdrawalRequestCount)
            assertEquals(0, repository.logoutRequestCount)

            pending.complete(AuthOperationResult.Success)
            runCurrent()
            assertState(viewModel, SettingsSessionState.SignedOut)
        }

    @Test
    fun failedLogoutAllowsDismissAndRetry() =
        runTest(dispatcher) {
            val repository =
                FakeSettingsAuthRepository().apply { logoutOperation = { AuthOperationResult.Failure } }
            val viewModel = createViewModel(repository)
            runCurrent()
            viewModel.logout()
            runCurrent()
            assertState(viewModel, SettingsSessionState.LogoutFailed)

            viewModel.onErrorDismissed()
            assertState(viewModel, SettingsSessionState.Idle)
            repository.logoutOperation = { AuthOperationResult.Success }
            viewModel.logout()
            runCurrent()
            assertEquals(2, repository.logoutRequestCount)
            assertState(viewModel, SettingsSessionState.SignedOut)
        }

    @Test
    fun failedWithdrawalAllowsDismissAndRetry() =
        runTest(dispatcher) {
            val repository =
                FakeSettingsAuthRepository().apply {
                    withdrawalOperation = { AuthOperationResult.Failure }
                }
            val viewModel = createViewModel(repository)
            runCurrent()
            viewModel.withdraw()
            runCurrent()
            assertState(viewModel, SettingsSessionState.WithdrawalFailed)

            viewModel.onErrorDismissed()
            assertState(viewModel, SettingsSessionState.Idle)
            repository.withdrawalOperation = { AuthOperationResult.Success }
            viewModel.withdraw()
            runCurrent()
            assertEquals(2, repository.withdrawalRequestCount)
            assertState(viewModel, SettingsSessionState.SignedOut)
        }

    @Test
    fun unsupportedOperationsProduceTheirOwnErrors() =
        runTest(dispatcher) {
            val repository =
                FakeSettingsAuthRepository().apply {
                    logoutOperation = { AuthOperationResult.NotSupported }
                    withdrawalOperation = { AuthOperationResult.NotSupported }
                }
            val viewModel = createViewModel(repository)
            runCurrent()
            viewModel.logout()
            runCurrent()
            assertState(viewModel, SettingsSessionState.LogoutFailed)
            viewModel.withdraw()
            runCurrent()

            assertState(viewModel, SettingsSessionState.WithdrawalFailed)
        }

    @Test
    fun unexpectedExceptionFailsOnlyTheRequestedOperation() =
        runTest(dispatcher) {
            val repository =
                FakeSettingsAuthRepository().apply { logoutOperation = { error("offline") } }
            val viewModel = createViewModel(repository)
            runCurrent()
            viewModel.logout()
            runCurrent()
            assertState(viewModel, SettingsSessionState.LogoutFailed)
        }

    @Test
    fun cancellationClearsProgressWithoutErrorAndAllowsRetry() =
        runTest(dispatcher) {
            for (isLogout in listOf(true, false)) {
                val repository =
                    FakeSettingsAuthRepository().apply {
                        logoutOperation = { throw CancellationException("cancelled") }
                        withdrawalOperation = { throw CancellationException("cancelled") }
                    }
                val viewModel = createViewModel(repository)
                runCurrent()
                val action = if (isLogout) viewModel::logout else viewModel::withdraw
                action()
                runCurrent()
                assertState(viewModel, SettingsSessionState.Idle)

                repository.logoutOperation = { AuthOperationResult.Success }
                repository.withdrawalOperation = { AuthOperationResult.Success }
                action()
                runCurrent()
                assertState(viewModel, SettingsSessionState.SignedOut)
            }
        }

    private fun createViewModel(repository: AuthRepository): SettingsViewModel =
        SettingsViewModel(repository).also { viewModels += it }

    private fun assertState(
        viewModel: SettingsViewModel,
        expected: SettingsSessionState,
    ) {
        assertEquals(expected, viewModel.uiState.value)
    }
}
