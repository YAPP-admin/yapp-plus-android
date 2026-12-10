package com.yapp.plus.domain.auth.model

sealed interface AuthOperationResult {
    data object Success : AuthOperationResult

    data object Failure : AuthOperationResult

    data object NotSupported : AuthOperationResult
}
