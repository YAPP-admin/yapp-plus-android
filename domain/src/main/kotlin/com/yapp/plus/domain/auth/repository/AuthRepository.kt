package com.yapp.plus.domain.auth.repository

import com.yapp.plus.domain.auth.model.AuthOperationResult
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.GoogleLoginCredential
import com.yapp.plus.domain.auth.model.SessionAccess
import com.yapp.plus.domain.signup.model.Name
import com.yapp.plus.domain.signup.model.PhoneNumber
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface AuthRepository {
    suspend fun authenticateWithGoogle(credential: GoogleLoginCredential): AuthResult

    suspend fun register(
        registrationToken: String,
        name: Name,
        phoneNumber: PhoneNumber,
    ): AuthResult

    suspend fun hasStoredSession(): Boolean

    suspend fun restoreSessionAccess(): SessionAccess =
        if (hasStoredSession()) SessionAccess.Unavailable else SessionAccess.SignedOut

    fun observeRefreshRejection(): Flow<Boolean> = flowOf(false)

    fun observeApprovalRequired(): Flow<Boolean> = flowOf(false)

    suspend fun logout(): AuthOperationResult = AuthOperationResult.NotSupported

    suspend fun withdraw(): AuthOperationResult = AuthOperationResult.NotSupported
}
