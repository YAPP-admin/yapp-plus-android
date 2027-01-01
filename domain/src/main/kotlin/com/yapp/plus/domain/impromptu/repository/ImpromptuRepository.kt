package com.yapp.plus.domain.impromptu.repository

import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuParticipants
import com.yapp.plus.domain.impromptu.model.ImpromptuThumbnailImage
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import com.yapp.plus.domain.result.YappResult

interface ImpromptuRepository {
    suspend fun fetchDetail(id: Long): YappResult<ImpromptuDetail, ImpromptuFailure>

    suspend fun fetchParticipants(id: Long): YappResult<ImpromptuParticipants, ImpromptuFailure>

    suspend fun fetchThumbnailImage(id: Long): YappResult<ImpromptuThumbnailImage, ImpromptuFailure>

    /** 사진 예약과 서명 헤더를 사용하는 업로드를 완료한 뒤 생성에 쓸 참조를 반환한다. */
    suspend fun uploadThumbnail(
        contentType: String,
        bytes: ByteArray,
    ): YappResult<ImpromptuUploadedPhoto, ImpromptuFailure>

    /** 전송 뒤 생성 여부를 확정할 수 없으면 CreationUnconfirmed를 반환하고 자동 재전송하지 않는다. */
    suspend fun createImpromptu(draft: ImpromptuDraft): YappResult<Long, ImpromptuFailure>
}
