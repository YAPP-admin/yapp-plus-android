package com.yapp.plus.notification

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PushTargetContractTest {
    @Test
    fun teamPhotoApprovalGeneralPushOpensHomeWithoutSessionId() {
        val intent =
            Intent()
                .putExtra(PUSH_SOURCE, PUSH_GENERAL)
                .putExtra(PUSH_NAVIGATION_TARGET, "HOME")

        assertEquals("HOME", PushNotifications.parseMainTarget(intent))
        assertNull(PushNotifications.parseSessionId(intent))
        assertNull(PushNotifications.parseMainTarget(intent.putExtra(PUSH_SOURCE, PUSH_POST)))
    }

    @Test
    fun homeReminderAndGeneralListHaveDistinctTargets() {
        val intent =
            Intent()
                .putExtra(PUSH_SOURCE, PUSH_SESSION_REMINDER)
                .putExtra(PUSH_NAVIGATION_TARGET, "HOME")
                .putExtra(PUSH_SESSION_ID, "42")
        assertEquals("HOME", PushNotifications.parseMainTarget(intent))
        assertNull(PushNotifications.parseSessionId(intent))
        intent.putExtra(PUSH_SESSION_ID, "0")
        assertNull(PushNotifications.parseMainTarget(intent))
        intent.putExtra(PUSH_SOURCE, "GENERAL").putExtra(PUSH_NAVIGATION_TARGET, "NOTIFICATION_LIST")
        assertEquals("NOTIFICATION_LIST", PushNotifications.parseMainTarget(intent))
    }
}
