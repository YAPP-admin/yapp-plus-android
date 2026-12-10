package com.yapp.plus.feature.community.settlement.model

import com.yapp.plus.core.ui.pagination.CursorPageState
import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.model.SettlementSummary

data class SettlementScreenState(
    val detail: YappResult<SettlementDetail, AfterpartyFailure>? = null,
    val afterparty: AfterpartyDetail? = null,
    val summary: YappResult<SettlementSummary, AfterpartyFailure>? = null,
    val people: YappResult<List<AfterpartyPerson>, AfterpartyFailure>? = null,
    val peoplePage: CursorPageState = CursorPageState(),
    val paymentPage: CursorPageState = CursorPageState(),
    val filter: SettlementPaymentStatus = SettlementPaymentStatus.UNPAID,
    val failure: AfterpartyFailure? = null,
    val payments: YappResult<List<SettlementDetail>, AfterpartyFailure>? = null,
    val submittingSettlementId: Long? = null,
    val paymentCompleted: Boolean = false,
)
