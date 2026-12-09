package com.yapp.plus.feature.splash

import com.yapp.plus.domain.auth.AuthRepository
import com.yapp.plus.domain.auth.AuthResult
import com.yapp.plus.domain.auth.GoogleLoginCredential
import com.yapp.plus.domain.signup.Name
import com.yapp.plus.domain.signup.PhoneNumber

internal class FakeSplashAuthRepository(
    private val checkSession: suspend () -> Boolean,
) : AuthRepository {
    override suspend fun hasStoredSession(): Boolean = checkSession()

    override suspend fun authenticateWithGoogle(credential: GoogleLoginCredential): AuthResult =
        error("Unexpected Google authentication")

    override suspend fun register(
        registrationToken: String,
        name: Name,
        phoneNumber: PhoneNumber,
    ): AuthResult = error("Unexpected registration")
}
