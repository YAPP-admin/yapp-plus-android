package com.yapp.plus.core.network.auth

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class TokenStore(
    initialTokens: Tokens? = null,
    private val persistence: TokenPersistence? = null,
) {
    private val mutex = Mutex()
    private val mutableSessionPresence = MutableStateFlow(initialTokens != null)
    val sessionPresence = mutableSessionPresence.asStateFlow()
    private val mutableRefreshRejected = MutableStateFlow(false)
    val refreshRejected = mutableRefreshRejected.asStateFlow()
    private val mutableApprovalRequired = MutableStateFlow(false)
    val approvalRequired = mutableApprovalRequired.asStateFlow()
    private var cachedTokens: Tokens? = initialTokens
    private var isInitialized = initialTokens != null

    suspend fun currentTokens(): Tokens? =
        mutex.withLock {
            ensureInitialized()
            cachedTokens
        }

    internal suspend fun requireApproval(expected: Tokens) {
        mutex.withLock {
            ensureInitialized()
            if (cachedTokens?.sessionId === expected.sessionId) mutableApprovalRequired.value = true
        }
    }

    suspend fun confirmApproval(expected: Tokens) {
        mutex.withLock {
            ensureInitialized()
            if (cachedTokens?.sessionId === expected.sessionId) mutableApprovalRequired.value = false
        }
    }

    suspend fun updateTokens(tokens: Tokens?) {
        mutex.withLock { persistTokens(tokens) }
    }

    suspend fun replaceTokens(
        expected: Tokens,
        updated: Tokens?,
    ): Boolean = replaceTokens(expected, updated, isRefreshRejected = false)

    internal suspend fun rejectRefresh(expected: Tokens): Boolean =
        replaceTokens(expected, updated = null, isRefreshRejected = true)

    private suspend fun replaceTokens(
        expected: Tokens,
        updated: Tokens?,
        isRefreshRejected: Boolean,
    ): Boolean =
        mutex.withLock {
            ensureInitialized()
            if (cachedTokens !== expected) return false
            persistTokens(updated, isRefreshRejected)
            true
        }

    private suspend fun ensureInitialized() {
        if (isInitialized) return
        cachedTokens = persistence?.fetchTokens()
        mutableSessionPresence.value = cachedTokens != null
        isInitialized = true
    }

    private suspend fun persistTokens(
        updated: Tokens?,
        isRefreshRejected: Boolean = false,
    ) {
        withContext(NonCancellable) {
            persistence?.updateTokens(updated)
            if (cachedTokens?.sessionId !== updated?.sessionId || updated == null) {
                mutableApprovalRequired.value = false
            }
            cachedTokens = updated
            mutableSessionPresence.value = updated != null
            mutableRefreshRejected.value = isRefreshRejected
            isInitialized = true
        }
    }
}
