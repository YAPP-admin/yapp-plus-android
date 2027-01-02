package com.yapp.plus.feature.community.impromptu

import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.result.YappResult

internal fun interface ImpromptuPhotoReader {
    suspend fun read(uri: String): YappResult<ImpromptuLocalPhoto, ImpromptuFailure>
}
