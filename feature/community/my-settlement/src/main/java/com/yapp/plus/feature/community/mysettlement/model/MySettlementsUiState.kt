package com.yapp.plus.feature.community.mysettlement.model

import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.afterparty.AfterpartySettlements
import com.yapp.plus.domain.result.YappResult

internal data class MySettlementsUiState(
    val result: YappResult<List<AfterpartySettlements>, AfterpartyFailure>? = null,
)
