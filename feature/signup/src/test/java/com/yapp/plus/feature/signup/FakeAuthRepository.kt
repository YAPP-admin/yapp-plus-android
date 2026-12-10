package com.yapp.plus.feature.signup

import com.yapp.plus.domain.auth.model.AuthFailure
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.repository.AuthRepository
import com.yapp.plus.domain.signup.model.Name
import com.yapp.plus.domain.signup.model.PhoneNumber

internal class FakeAuthRepository : AuthRepository {
    var registrationResult: AuthResult = AuthResult.Failed(AuthFailure.Unavailable)
    var onRegister: suspend () -> AuthResult = { registrationResult }
    val registrations = mutableListOf<Pair<Name, PhoneNumber>>()

    override suspend fun authenticateWithGoogle(credential: GoogleLoginCredential): AuthResult =
        AuthResult.Failed(AuthFailure.Unavailable)

    override suspend fun register(
        registrationToken: String,
        name: Name,
        phoneNumber: PhoneNumber,
    ): AuthResult {
        registrations += name to phoneNumber
        return onRegister()
    }

    override suspend fun hasStoredSession(): Boolean = false
}
