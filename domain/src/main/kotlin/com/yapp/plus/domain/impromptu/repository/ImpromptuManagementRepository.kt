package com.yapp.plus.domain.impromptu.repository

import com.yapp.plus.domain.impromptu.model.ImpromptuManagementFailure
import com.yapp.plus.domain.result.YappResult

interface ImpromptuManagementRepository {
    suspend fun closeRecruitment(id: Long): YappResult<Unit, ImpromptuManagementFailure>

    suspend fun deleteImpromptu(id: Long): YappResult<Unit, ImpromptuManagementFailure>
}
