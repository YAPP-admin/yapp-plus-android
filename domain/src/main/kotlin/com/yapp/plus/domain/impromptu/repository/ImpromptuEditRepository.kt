package com.yapp.plus.domain.impromptu.repository

import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuEditDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuEditFailure
import com.yapp.plus.domain.result.YappResult

interface ImpromptuEditRepository {
    /**
     * photo가 null이면 현재 대표 사진을 유지하고, 교체 시 신규 업로드 예약을 전달한다.
     * 불확실한 수정 응답은 재전송하지 않고 현재 상세를 조회해 확인한다.
     */
    suspend fun editImpromptu(
        original: ImpromptuDetail,
        draft: ImpromptuEditDraft,
    ): YappResult<Unit, ImpromptuEditFailure>
}
