package com.yapp.plus.data.notification

import com.yapp.plus.domain.notification.model.Notification
import com.yapp.plus.domain.notification.model.SettlementNotificationTarget
import java.time.LocalDate

private const val TARGET_SETTLEMENT = "SETTLEMENT"

private const val TYPE_GENERAL = "GENERAL"
private const val TYPE_POST = "POST"
private const val TYPE_SESSION_REMINDER = "SESSION_REMINDER"
private const val TYPE_SETTLEMENT = "SETTLEMENT"
private const val TARGET_HOME = "HOME"
private const val TARGET_SESSION_SCHEDULE = "SESSION_SCHEDULE"

data class NotificationData(
    val id: Long,
    val content: String,
    val sentDate: String,
    val type: String,
    val postId: Long?,
    val sessionId: Long? = null,
    val navigationTarget: String? = null,
    val afterpartyId: Long? = null,
    val settlementId: Long? = null,
) {
    internal fun toDomain(): Notification {
        require(id > 0 && content.isNotBlank())
        when (type) {
            TYPE_GENERAL, TYPE_SESSION_REMINDER, TYPE_SETTLEMENT -> require(postId == null)
            TYPE_POST -> require(postId != null && postId > 0)
            else -> error("Unknown notification type")
        }
        val scheduleId =
            sessionId?.takeIf { it > 0 && type == TYPE_SESSION_REMINDER && navigationTarget == TARGET_SESSION_SCHEDULE }
        val target =
            if (type == TYPE_SETTLEMENT &&
                navigationTarget == TARGET_SETTLEMENT &&
                afterpartyId != null &&
                afterpartyId > 0 &&
                settlementId != null &&
                settlementId > 0
            ) {
                SettlementNotificationTarget(afterpartyId, settlementId)
            } else {
                null
            }
        val opensHome =
            navigationTarget == TARGET_HOME &&
                when (type) {
                    TYPE_GENERAL -> true
                    TYPE_SESSION_REMINDER -> sessionId != null && sessionId > 0
                    else -> false
                }
        return Notification(
            id,
            content,
            LocalDate.parse(sentDate),
            postId,
            sessionId = scheduleId,
            settlement = target,
            opensHome = opensHome,
        )
    }
}
