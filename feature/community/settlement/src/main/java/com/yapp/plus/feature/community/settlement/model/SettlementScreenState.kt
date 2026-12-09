package com.yapp.plus.feature.community.settlement.model

import com.yapp.plus.domain.afterparty.AfterpartyDetail
import com.yapp.plus.domain.afterparty.AfterpartyFailure
import com.yapp.plus.domain.afterparty.AfterpartyPerson
import com.yapp.plus.domain.afterparty.SettlementDetail
import com.yapp.plus.domain.afterparty.SettlementPaymentStatus
import com.yapp.plus.domain.afterparty.SettlementSummary
import com.yapp.plus.domain.result.YappResult

data class SettlementScreenState(
    val detail: YappResult<SettlementDetail, AfterpartyFailure>? = null,
    val afterparty: AfterpartyDetail? = null,
    val summary: YappResult<SettlementSummary, AfterpartyFailure>? = null,
    val people: YappResult<List<AfterpartyPerson>, AfterpartyFailure>? = null,
    val filter: SettlementPaymentStatus = SettlementPaymentStatus.UNPAID,
    val failure: AfterpartyFailure? = null,
    val payments: YappResult<List<SettlementDetail>, AfterpartyFailure>? = null,
    val submittingSettlementId: Long? = null,
    val paymentCompleted: Boolean = false,
)
