package com.yapp.plus.core.datastore

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class TeamAttendanceResultDataStoreTest {
    @get:Rule val directory = TemporaryFolder()

    @Test
    fun restoresLatestResultForEachAccountAndSession() =
        runTest {
            val file = File(directory.root, "results")
            val firstScope = CoroutineScope(coroutineContext + SupervisorJob())
            val first = TeamAttendanceResultDataStore(file, firstScope)
            first.markShown(1L, 42L, "1:REJECTED")
            first.markShown(2L, 42L, "0:ABSENT")
            first.markShown(1L, 42L, "2:COMPLETED")
            first.markShown(1L, 43L, "3:COMPLETED")
            firstScope.coroutineContext[Job]!!.cancelAndJoin()
            val secondScope = CoroutineScope(coroutineContext + SupervisorJob())
            try {
                val restored = TeamAttendanceResultDataStore(file, secondScope)
                assertEquals(mapOf(42L to "2:COMPLETED", 43L to "3:COMPLETED"), restored.fetchRecords(1L))
                assertEquals(mapOf(42L to "0:ABSENT"), restored.fetchRecords(2L))
                assertEquals(emptyMap<Long, String>(), restored.fetchRecords(3L))
            } finally {
                secondScope.coroutineContext[Job]!!.cancelAndJoin()
            }
        }
}
