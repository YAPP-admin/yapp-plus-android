package com.yapp.plus.feature.community.afterparty.model

import com.yapp.plus.domain.afterparty.AfterpartyDetail
import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.afterparty.AfterpartyPerson
import com.yapp.plus.domain.afterparty.AfterpartyResponse
import com.yapp.plus.domain.afterparty.SettlementItem
import com.yapp.plus.domain.afterparty.SettlementSummary
import com.yapp.plus.domain.result.YappResult

data class AfterpartyScreenState(
    val detail: YappResult<AfterpartyDetail, AfterpartyFailure>? = null,
    val attendees: YappResult<List<AfterpartyPerson>, AfterpartyFailure>? = null,
    val settlements: YappResult<List<SettlementItem>, AfterpartyFailure>? = null,
    val ownerSummaries: Map<Long, SettlementSummary> = emptyMap(),
    val submitting: Boolean = false,
    val voteConfirmation: AfterpartyResponse? = null,
    val failure: AfterpartyFailure? = null,
)
