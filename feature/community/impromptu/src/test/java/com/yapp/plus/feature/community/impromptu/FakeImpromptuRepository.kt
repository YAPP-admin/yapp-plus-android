package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import com.yapp.plus.domain.impromptu.model.ImpromptuThumbnailImage
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import com.yapp.plus.domain.result.YappResult

internal class FakeImpromptuRepository : ImpromptuRepository {
    var detail: suspend () -> YappResult<ImpromptuDetail, ImpromptuFailure> = {
        YappResult.Success(ImpromptuFeatureFixtures.detail)
    }
    var members: suspend () -> YappResult<ImpromptuParticipants, ImpromptuFailure> = {
        YappResult.Success(ImpromptuFeatureFixtures.people)
    }
    var image: suspend () -> YappResult<ImpromptuThumbnailImage, ImpromptuFailure> = {
        YappResult.Success(ImpromptuFeatureFixtures.image)
    }
    var upload: suspend () -> YappResult<ImpromptuUploadedPhoto, ImpromptuFailure> = {
        YappResult.Success(ImpromptuFeatureFixtures.uploaded)
    }
    var create: suspend () -> YappResult<Long, ImpromptuFailure> = {
        YappResult.Success(ImpromptuFeatureFixtures.CREATED_ID)
    }
    var detailCalls = 0
    var memberCalls = 0
    var imageCalls = 0
    var uploadCalls = 0
    val drafts = mutableListOf<ImpromptuDraft>()

    override suspend fun fetchDetail(id: Long): YappResult<ImpromptuDetail, ImpromptuFailure> {
        detailCalls++
        return detail()
    }

    override suspend fun fetchParticipants(
        id: Long,
    ): YappResult<
        ImpromptuParticipants,
        ImpromptuFailure,
    > {
        memberCalls++
        return members()
    }

    override suspend fun fetchThumbnailImage(
        id: Long,
    ): YappResult<
        ImpromptuThumbnailImage,
        ImpromptuFailure,
    > {
        imageCalls++
        return image()
    }

    override suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ): YappResult<ImpromptuUploadedPhoto, ImpromptuFailure> {
        uploadCalls++
        return upload()
    }

    override suspend fun createImpromptu(
        draft: ImpromptuDraft,
    ): YappResult<
        Long,
        ImpromptuFailure,
    > {
        drafts += draft
        return create()
    }
}
