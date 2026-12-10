package com.yapp.plus.feature.community.mysettlement.model

import com.yapp.plus.core.ui.pagination.CursorPageState
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.AfterpartySettlements

internal data class MySettlementsUiState(
    val result: YappResult<List<AfterpartySettlements>, AfterpartyFailure>? = null,
    val page: CursorPageState = CursorPageState(),
)
