package com.yapp.plus.feature.home.notification

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yapp.plus.feature.home.notification.model.HomeNotificationUiModel
import com.yapp.plus.core.designsystem.R as DesignSystemR

internal object HomeNotificationPreviewData {
    @Composable
    fun notifications(): List<HomeNotificationUiModel> =
        listOf(
            HomeNotificationUiModel(
                1L,
                stringResource(DesignSystemR.string.home_preview_notification_session),
                stringResource(DesignSystemR.string.home_preview_notification_date),
            ),
            HomeNotificationUiModel(
                2L,
                stringResource(DesignSystemR.string.home_preview_notification_place),
                stringResource(DesignSystemR.string.home_preview_notification_date),
            ),
            HomeNotificationUiModel(
                3L,
                stringResource(DesignSystemR.string.home_preview_notification_notice),
                stringResource(DesignSystemR.string.home_preview_notification_date),
            ),
        )
}
