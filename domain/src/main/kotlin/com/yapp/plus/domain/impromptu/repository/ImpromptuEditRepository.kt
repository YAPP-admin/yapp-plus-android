package com.yapp.plus.domain.impromptu.repository

import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuDraft
import com.yapp.plus.domain.impromptu.model.ImpromptuEditFailure
import com.yapp.plus.domain.result.YappResult

interface ImpromptuEditRepository {
    /**
     * 현재 앱 조회 응답에는 기존 사진 저장 참조가 없다. 직접 선택해 업로드한 신규 사진 예약만 전달한다.
     * 불확실한 수정 응답은 재전송하지 않고 현재 상세를 조회해 확인한다.
     */
    suspend fun editImpromptu(
        original: ImpromptuDetail,
        draft: ImpromptuDraft,
    ): YappResult<Unit, ImpromptuEditFailure>
}
