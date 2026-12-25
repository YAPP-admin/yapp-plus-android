package com.yapp.plus.data.auth.repository

import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.auth.TokenStore
import com.yapp.plus.core.network.auth.Tokens
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.data.auth.datasource.auth.ApprovalCheckResult
import com.yapp.plus.data.auth.datasource.auth.AuthDataSource
import com.yapp.plus.data.auth.datasource.auth.AuthResponseResult
import com.yapp.plus.data.auth.datasource.session.SessionProfileDataSource
import com.yapp.plus.domain.auth.model.AuthFailure
import com.yapp.plus.domain.auth.model.AuthOperationResult
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.domain.auth.repository.AuthRepository
import com.yapp.plus.domain.signup.model.Name
import com.yapp.plus.domain.signup.model.PhoneNumber
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl(
    private val dataSource: AuthDataSource,
    private val tokenStore: TokenStore,
    private val profileSource: SessionProfileDataSource,
) : AuthRepository {
    override suspend fun authenticateWithGoogle(credential: GoogleLoginCredential): AuthResult =
        execute {
            dataSource.authenticateWithGoogle(
                idToken = credential.idToken,
                nonce = credential.rawNonce,
            )
        }

    override suspend fun register(
        registrationToken: String,
        name: Name,
        phoneNumber: PhoneNumber,
    ): AuthResult =
        execute {
            val e164PhoneNumber =
                phoneNumber.toE164OrNull()
                    ?: return@execute AuthResponseResult.Failed(AuthFailure.InvalidRequest)
            dataSource.register(
                registrationToken = registrationToken,
                name = name.value.trim(),
                phoneNumber = e164PhoneNumber,
            )
        }

    override fun observeRefreshRejection() = tokenStore.refreshRejected

    override fun observeApprovalRequired() = tokenStore.approvalRequired

    override suspend fun hasStoredSession(): Boolean = tokenStore.currentTokens() != null

    override suspend fun restoreSessionAccess(): SessionAccess {
        val tokens = tokenStore.currentTokens() ?: return SessionAccess.SignedOut
        val check = invokeRequest { dataSource.checkMemberApproval() }
        val current = tokenStore.currentTokens() ?: return SessionAccess.SignedOut
        if (current.storageKey != tokens.storageKey) return SessionAccess.Unavailable
        return when (check) {
            is NetworkRequestResult.Success -> {
                if (check.data == ApprovalCheckResult.Approved) tokenStore.confirmApproval(current)
                resolveApproval(check.data)
            }
            is NetworkRequestResult.Error -> SessionAccess.Unavailable
        }
    }

    private fun resolveApproval(result: ApprovalCheckResult): SessionAccess =
        when (result) {
            ApprovalCheckResult.Approved -> SessionAccess.Approved
            // The endpoint denies both PENDING and REJECTED. Only fresh Google authentication
            // distinguishes them; never mislabel a pending member subsequently rejected.
            ApprovalCheckResult.NotApproved,
            ApprovalCheckResult.AuthenticationRejected,
            ApprovalCheckResult.Unavailable,
            -> SessionAccess.Unavailable
        }

    override suspend fun logout(): AuthOperationResult =
        runSessionOperation {
            val refreshToken =
                checkNotNull(tokenStore.currentTokens()?.refreshToken) {
                    "Cannot log out without a stored refresh token"
                }
            dataSource.logout(refreshToken)
            tokenStore.updateTokens(null)
        }

    override suspend fun withdraw(): AuthOperationResult =
        runSessionOperation {
            checkNotNull(tokenStore.currentTokens()) {
                "Cannot withdraw without a stored session"
            }
            dataSource.withdraw()
            tokenStore.updateTokens(null)
        }

    private suspend fun execute(request: suspend () -> AuthResponseResult): AuthResult {
        val responseResult =
            when (val requestResult = invokeRequest(request)) {
                is NetworkRequestResult.Success -> requestResult.data
                is NetworkRequestResult.Error -> return AuthResult.Failed(AuthFailure.Unavailable)
            }

        return try {
            when (val result = responseResult) {
                is AuthResponseResult.SignedIn -> {
                    saveSession(result)
                    if (result.access == SessionAccess.Approved) {
                        AuthResult.SignedIn
                    } else {
                        AuthResult.ReviewRequired(result.access)
                    }
                }

                is AuthResponseResult.SignupRequired ->
                    AuthResult.SignupRequired(result.registrationToken)

                is AuthResponseResult.Failed -> AuthResult.Failed(result.reason, result.fieldErrors)
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            AuthResult.Failed(AuthFailure.Unavailable)
        }
    }

    private suspend fun saveSession(result: AuthResponseResult.SignedIn) {
        val tokens = Tokens(result.accessToken, result.refreshToken)
        tokenStore.updateTokens(tokens)
        try {
            check(profileSource.updateName(tokens.storageKey, result.userName))
        } catch (exception: Exception) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                tokenStore.replaceTokens(tokens, null)
            }
            throw exception
        }
    }

    private suspend fun runSessionOperation(operation: suspend () -> Unit): AuthOperationResult =
        when (invokeRequest(operation)) {
            is NetworkRequestResult.Success -> AuthOperationResult.Success
            is NetworkRequestResult.Error -> AuthOperationResult.Failure
        }
}
