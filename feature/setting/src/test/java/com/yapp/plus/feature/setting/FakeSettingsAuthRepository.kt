package com.yapp.plus.feature.setting

import com.yapp.plus.domain.auth.model.AuthOperationResult
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.repository.AuthRepository
import com.yapp.plus.domain.signup.model.Name
import com.yapp.plus.domain.signup.model.PhoneNumber

internal class FakeSettingsAuthRepository : AuthRepository {
    var logoutOperation: suspend () -> AuthOperationResult = { AuthOperationResult.Success }
    var withdrawalOperation: suspend () -> AuthOperationResult = { AuthOperationResult.Success }
    var logoutRequestCount: Int = 0
        private set
    var withdrawalRequestCount: Int = 0
        private set

    override suspend fun hasStoredSession(): Boolean = error("Unexpected session check")

    override suspend fun authenticateWithGoogle(credential: GoogleLoginCredential): AuthResult =
        error("Unexpected Google authentication")

    override suspend fun register(
        registrationToken: String,
        name: Name,
        phoneNumber: PhoneNumber,
    ): AuthResult = error("Unexpected registration")

    override suspend fun logout(): AuthOperationResult {
        logoutRequestCount++
        return logoutOperation()
    }

    override suspend fun withdraw(): AuthOperationResult {
        withdrawalRequestCount++
        return withdrawalOperation()
    }
}
