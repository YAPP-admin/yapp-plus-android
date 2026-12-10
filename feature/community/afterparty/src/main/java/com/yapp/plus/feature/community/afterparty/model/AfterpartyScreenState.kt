package com.yapp.plus.feature.community.afterparty.model

import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementSummary

data class AfterpartyScreenState(
    val detail: YappResult<AfterpartyDetail, AfterpartyFailure>? = null,
    val attendees: YappResult<List<AfterpartyPerson>, AfterpartyFailure>? = null,
    val settlements: YappResult<List<SettlementItem>, AfterpartyFailure>? = null,
    val ownerSummaries: Map<Long, SettlementSummary> = emptyMap(),
    val submitting: Boolean = false,
    val failure: AfterpartyFailure? = null,
)
