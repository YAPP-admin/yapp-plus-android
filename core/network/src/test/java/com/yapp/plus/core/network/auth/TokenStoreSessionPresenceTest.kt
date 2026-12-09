package com.yapp.plus.core.network.auth

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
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
            val tokens = checkNotNull(store.currentTokens())
            assertTrue(store.sessionPresence.value)
            assertTrue(runCatching { store.rejectRefresh(tokens) }.isFailure)
            assertTrue(store.sessionPresence.value)
            assertFalse(store.refreshRejected.value)
            failWrites = false
            assertTrue(store.rejectRefresh(tokens))
            assertFalse(store.sessionPresence.value)
            assertTrue(store.refreshRejected.value)
        }

    @Test
    fun rejectionOfAnOldTokenDoesNotAffectTheNewLogin() =
        runTest {
            val expired = Tokens("old-access", "old-refresh")
            val newLogin = Tokens("new-access", "new-refresh")
            val store = TokenStore(expired)
            store.updateTokens(newLogin)

            assertFalse(store.rejectRefresh(expired))
            assertFalse(store.refreshRejected.value)
            assertSame(newLogin, store.currentTokens())
        }
}
