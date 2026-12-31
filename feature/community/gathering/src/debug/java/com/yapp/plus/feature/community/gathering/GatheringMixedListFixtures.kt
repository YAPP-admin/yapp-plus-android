package com.yapp.plus.feature.community.gathering

import android.content.Context
import com.yapp.plus.domain.gathering.model.GatheringCard
import com.yapp.plus.domain.gathering.model.GatheringListItem
import com.yapp.plus.domain.gathering.model.ImpromptuCard
import java.time.LocalDate
import java.time.LocalTime
import com.yapp.plus.core.designsystem.R as DesignSystemR

internal fun Context.mixedListPreviewItems(): List<GatheringListItem> {
    val dinner =
        ImpromptuCard(
            id = 1,
            title = getString(DesignSystemR.string.gathering_preview_dinner_title),
            body = getString(DesignSystemR.string.gathering_preview_dinner_body),
            thumbnailUrl = null,
            startsDate = LocalDate.of(2026, 3, 21),
            startsTime = LocalTime.of(18, 30),
            isRecruiting = true,
            participantCount = 5,
            capacity = 8,
        )
    val study =
        GatheringCard(
            id = 1,
            title = getString(DesignSystemR.string.gathering_preview_study_title),
            subtitle = getString(DesignSystemR.string.gathering_preview_study_body),
            thumbnailUrl = null,
            recruitmentClosesAt = "2026-03-25T12:00:00Z",
            isRecruiting = false,
            participantCount = 4,
            capacity = 5,
        )
    return listOf(
        dinner,
        study,
        dinner.copy(
            id = 2,
            title = getString(DesignSystemR.string.gathering_preview_running_title),
            body = getString(DesignSystemR.string.gathering_preview_running_body),
            startsTime = null,
            participantCount = 3,
            capacity = 10,
        ),
        study.copy(
            id = 2,
            title = getString(DesignSystemR.string.gathering_preview_paper_title),
            subtitle = getString(DesignSystemR.string.gathering_preview_paper_body),
            recruitmentClosesAt = "2026-03-26T11:00:00Z",
            participantCount = 5,
        ),
    )
}

internal fun Context.flashPreviewItems(): List<ImpromptuCard> =
    mixedListPreviewItems().filterIsInstance<ImpromptuCard>() +
        (mixedListPreviewItems().first() as ImpromptuCard).copy(
            id = 3,
            title = getString(DesignSystemR.string.gathering_preview_closed_title),
            body = getString(DesignSystemR.string.gathering_preview_closed_body),
            startsDate = LocalDate.of(2026, 3, 14),
            startsTime = LocalTime.of(14, 0),
            participantCount = 6,
            capacity = 6,
            isRecruiting = false,
        )
