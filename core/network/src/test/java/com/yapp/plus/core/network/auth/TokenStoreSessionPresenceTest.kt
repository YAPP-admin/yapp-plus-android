package com.yapp.plus.core.network.auth

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenStoreSessionPresenceTest {
    @Test
    fun publishesRestorationAndRemovalOnlyAfterPersistenceSucceeds() =
        runTest {
            var failWrites = true
            val persistence =
                object : TokenPersistence {
                    override suspend fun fetchTokens() = Tokens("access", "refresh")

                    override suspend fun updateTokens(tokens: Tokens?) {
                        if (failWrites) error("storage unavailable")
                    }
                }
            val store = TokenStore(persistence = persistence)
            store.currentTokens()
            assertTrue(store.sessionPresence.value)
            assertTrue(runCatching { store.updateTokens(null) }.isFailure)
            assertTrue(store.sessionPresence.value)
            failWrites = false
            store.updateTokens(null)
            assertFalse(store.sessionPresence.value)
        }
}
