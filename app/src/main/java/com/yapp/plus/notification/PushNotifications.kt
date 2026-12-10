package com.yapp.plus.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.domain.notification.model.SettlementNotificationTarget

internal const val PUSH_TARGET_HOME = "HOME"
internal const val PUSH_TARGET_NOTIFICATION_LIST = "NOTIFICATION_LIST"

internal const val PUSH_SOURCE = "source"
internal const val PUSH_GENERAL = "GENERAL"
internal const val PUSH_POST = "POST"
internal const val PUSH_POST_ID = "postId"
internal const val PUSH_SESSION_REMINDER = "SESSION_REMINDER"
internal const val PUSH_SESSION_ID = "sessionId"
internal const val PUSH_NAVIGATION_TARGET = "navigationTarget"
internal const val PUSH_SESSION_SCHEDULE = "SESSION_SCHEDULE"
internal const val PUSH_NOTIFICATION_ID = "notificationId"
internal const val PUSH_SETTLEMENT = "SETTLEMENT"
internal const val PUSH_SETTLEMENT_ID = "settlementId"
internal const val PUSH_AFTERPARTY_ID = "afterpartyId"

internal object PushNotifications {
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel =
            NotificationChannel(
                context.getString(R.string.push_notification_channel_id),
                context.getString(R.string.push_notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        manager.createNotificationChannel(channel)
    }

    fun canShow(context: Context): Boolean {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = manager.getNotificationChannel(context.getString(R.string.push_notification_channel_id))
        return channel?.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun parsePostId(intent: Intent): Long? {
        if (intent.getStringExtra(PUSH_SOURCE) != PUSH_POST) return null
        return intent.getStringExtra(PUSH_POST_ID)?.toLongOrNull()?.takeIf { it > 0 }
    }

    fun parseMainTarget(intent: Intent): String? =
        when {
            intent.getStringExtra(PUSH_SOURCE) == PUSH_SESSION_REMINDER &&
                intent.getStringExtra(PUSH_NAVIGATION_TARGET) == PUSH_TARGET_HOME &&
                intent.getStringExtra(PUSH_SESSION_ID)?.toLongOrNull()?.let { it > 0 } == true -> PUSH_TARGET_HOME
            intent.getStringExtra(PUSH_SOURCE) == PUSH_GENERAL ->
                intent.getStringExtra(PUSH_NAVIGATION_TARGET)?.takeIf {
                    it == PUSH_TARGET_HOME || it == PUSH_TARGET_NOTIFICATION_LIST
                }
            else -> null
        }

    fun parseSessionId(intent: Intent): Long? {
        if (intent.getStringExtra(PUSH_SOURCE) != PUSH_SESSION_REMINDER) return null
        if (intent.getStringExtra(PUSH_NAVIGATION_TARGET) != PUSH_SESSION_SCHEDULE) return null
        return intent.getStringExtra(PUSH_SESSION_ID)?.toLongOrNull()?.takeIf { it > 0 }
    }

    fun parseSettlement(intent: Intent): SettlementNotificationTarget? {
        if (intent.getStringExtra(PUSH_SOURCE) != PUSH_SETTLEMENT) return null
        if (intent.getStringExtra(PUSH_NAVIGATION_TARGET) != PUSH_SETTLEMENT) return null
        val afterpartyId = intent.getStringExtra(PUSH_AFTERPARTY_ID)?.toLongOrNull()?.takeIf { it > 0 } ?: return null
        val settlementId = intent.getStringExtra(PUSH_SETTLEMENT_ID)?.toLongOrNull()?.takeIf { it > 0 } ?: return null
        return SettlementNotificationTarget(afterpartyId, settlementId)
    }
}

internal fun createPushChannel(context: Context) = PushNotifications.createChannel(context)

internal fun canShowPushNotifications(context: Context): Boolean = PushNotifications.canShow(context)

internal fun Intent.pushPostId(): Long? = PushNotifications.parsePostId(this)

internal fun Intent.pushSessionId(): Long? = PushNotifications.parseSessionId(this)

internal fun Intent.pushSettlement(): SettlementNotificationTarget? = PushNotifications.parseSettlement(this)
