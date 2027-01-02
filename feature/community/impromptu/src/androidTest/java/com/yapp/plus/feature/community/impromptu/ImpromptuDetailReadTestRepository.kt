package com.yapp.plus.feature.community.impromptu

import android.content.Context
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import com.yapp.plus.domain.impromptu.model.ImpromptuThumbnailImage
import com.yapp.plus.domain.impromptu.repository.ImpromptuParticipationRepository
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import com.yapp.plus.domain.result.YappResult
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DSR

internal class ImpromptuDetailReadTestRepository(
    context: Context,
) : ImpromptuRepository,
    ImpromptuParticipationRepository {
    private val preview = context.impromptuPreviewData()
    private val photo = "android.resource://${context.packageName}/${DSR.drawable.graphic_auth_complete}"
    var failDetail = false
    var failMembers = false
    var detailCalls = 0
    var memberCalls = 0
    var joins = 0
    var cancellations = 0
    private var joined = false

    override suspend fun fetchDetail(id: Long): YappResult<ImpromptuDetail, ImpromptuFailure> {
        detailCalls++
        return if (failDetail) {
            YappResult.Failure(ImpromptuFailure.Unavailable)
        } else {
            YappResult.Success(
                preview.detail.copy(
                    card =
                        preview.detail.card.copy(
                            thumbnailUrl = photo,
                            participantCount = if (joined) 6 else 5,
                        ),
                    openChatUrl = if (joined) "https://open.kakao.com/o/route-test" else null,
                ),
            )
        }
    }

    override suspend fun fetchParticipants(id: Long): YappResult<ImpromptuParticipants, ImpromptuFailure> {
        memberCalls++
        return if (failMembers) {
            YappResult.Failure(ImpromptuFailure.Unavailable)
        } else {
            YappResult.Success(
                ImpromptuParticipants(
                    participantCount = if (joined) 6 else 5,
                    capacity = 8,
                    participants =
                        if (joined) {
                            preview.participants +
                                preview.participants.last().copy(name = "테스트 참가자", isMe = true)
                        } else {
                            preview.participants
                        },
                ),
            )
        }
    }

    override suspend fun join(id: Long): YappResult.Success<Unit> {
        joins++
        joined = true
        return YappResult.Success(Unit)
    }

    override suspend fun cancelParticipation(id: Long): YappResult.Success<Unit> {
        cancellations++
        joined = false
        return YappResult.Success(Unit)
    }

    override suspend fun fetchThumbnailImage(id: Long) =
        YappResult.Success(ImpromptuThumbnailImage(photo, Instant.now().plusSeconds(300)))

    override suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ) = error("Read-only test")

    override suspend fun createImpromptu(draft: ImpromptuDraft) = error("Read-only test")
}
