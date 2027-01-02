package com.yapp.plus.feature.community.impromptu

import android.content.Context
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import com.yapp.plus.domain.impromptu.model.ImpromptuThumbnailImage
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import com.yapp.plus.domain.result.YappResult
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DSR

internal class ImpromptuDetailReadTestRepository(
    context: Context,
) : ImpromptuRepository {
    private val preview = context.impromptuPreviewData()
    private val photo = "android.resource://${context.packageName}/${DSR.drawable.graphic_auth_complete}"
    var failDetail = false
    var failMembers = false
    var detailCalls = 0
    var memberCalls = 0

    override suspend fun fetchDetail(id: Long): YappResult<ImpromptuDetail, ImpromptuFailure> {
        detailCalls++
        return if (failDetail) {
            YappResult.Failure(ImpromptuFailure.Unavailable)
        } else {
            YappResult.Success(preview.detail.copy(card = preview.detail.card.copy(thumbnailUrl = photo)))
        }
    }

    override suspend fun fetchParticipants(id: Long): YappResult<ImpromptuParticipants, ImpromptuFailure> {
        memberCalls++
        return if (failMembers) {
            YappResult.Failure(ImpromptuFailure.Unavailable)
        } else {
            YappResult.Success(ImpromptuParticipants(5, 8, preview.participants))
        }
    }

    override suspend fun fetchThumbnailImage(id: Long) =
        YappResult.Success(ImpromptuThumbnailImage(photo, Instant.now().plusSeconds(300)))

    override suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ) = error("Read-only test")

    override suspend fun createImpromptu(draft: ImpromptuDraft) = error("Read-only test")
}
