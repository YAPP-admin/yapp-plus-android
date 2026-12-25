package com.yapp.plus.data.auth

import com.yapp.plus.core.network.auth.TokenStore
import com.yapp.plus.data.auth.datasource.auth.ApprovalCheckResult
import com.yapp.plus.data.auth.datasource.auth.AuthResponseResult
import com.yapp.plus.data.auth.datasource.session.SessionProfileDataSource
import com.yapp.plus.data.auth.datasource.session.SessionTokenLocalDataSource
import com.yapp.plus.data.auth.repository.AuthRepositoryImpl
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.domain.signup.model.Name
import com.yapp.plus.domain.signup.model.PhoneNumber
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthProfileIntegrationTest {
    @Test fun loginAndSignupSaveServerNameAndLogoutRemovesIt() =
        runTest {
            val local = SessionTokenLocalDataSource(FakeSessionRecordStore())
            val tokens = TokenStore(persistence = local)
            val remote =
                FakeAuthDataSource().apply {
                    authenticationResult =
                        AuthResponseResult.SignedIn("access", "refresh", "서버 이름", SessionAccess.Approved)
                }
            val repository = AuthRepositoryImpl(remote, tokens, local)
            assertEquals(
                AuthResult.SignedIn,
                repository.authenticateWithGoogle(GoogleLoginCredential("token", "nonce")),
            )
            assertEquals("서버 이름", local.fetchName())
            repository.logout()
            assertNull(local.fetchName())
            assertNull(tokens.currentTokens())
            assertEquals(
                AuthResult.SignedIn,
                repository.register("reg", Name("입력 이름"), PhoneNumber("01012345678")),
            )
            assertEquals("서버 이름", local.fetchName())
        }

    @Test
    fun reviewRequiredRetainsLimitedSessionButNeverRestoresMemberAccessWithoutApproval() =
        runTest {
            val local = SessionTokenLocalDataSource(FakeSessionRecordStore())
            val tokens = TokenStore(persistence = local)
            val remote = FakeAuthDataSource()
            val repository = AuthRepositoryImpl(remote, tokens, local)
            for (access in listOf(SessionAccess.Pending, SessionAccess.Rejected, SessionAccess.Unavailable)) {
                remote.authenticationResult =
                    AuthResponseResult.SignedIn("access", "refresh", "이름", access)
                assertEquals(
                    AuthResult.ReviewRequired(access),
                    repository.authenticateWithGoogle(GoogleLoginCredential("token", "nonce")),
                )
                assertTrue(repository.hasStoredSession())
                remote.approvalCheck = ApprovalCheckResult.NotApproved
                assertEquals(SessionAccess.Unavailable, repository.restoreSessionAccess())
                remote.approvalCheck = ApprovalCheckResult.Unavailable
                assertEquals(SessionAccess.Unavailable, repository.restoreSessionAccess())
                remote.approvalCheck = ApprovalCheckResult.Approved
                assertEquals(SessionAccess.Approved, repository.restoreSessionAccess())
                repository.logout()
                assertEquals(SessionAccess.SignedOut, repository.restoreSessionAccess())
            }
        }

    @Test fun profileStorageFailureRollsBackTokens() =
        runTest {
            val tokens = TokenStore()
            val remote =
                FakeAuthDataSource().apply {
                    authenticationResult =
                        AuthResponseResult.SignedIn("access", "refresh", "이름", SessionAccess.Approved)
                }
            val profile =
                object : SessionProfileDataSource {
                    override suspend fun fetchName(): String? = null

                    override suspend fun updateName(
                        storageKey: String,
                        name: String?,
                    ): Boolean = error("disk failure")
                }
            val repository = AuthRepositoryImpl(remote, tokens, profile)
            assertTrue(
                repository.authenticateWithGoogle(
                    GoogleLoginCredential("token", "nonce"),
                ) is AuthResult.Failed,
            )
            assertNull(tokens.currentTokens())
        }
}
