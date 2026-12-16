package com.yapp.plus.feature.community.settlement

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementAccount
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.domain.settlement.model.SettlementDetail
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.repository.SettlementRepository

internal class FakeSettlementEditorRepository : SettlementRepository {
    var candidateFailure: AfterpartyFailure? = null
    var createFailure: AfterpartyFailure? = null
    var uploadResult: YappResult<Long, AfterpartyFailure> = YappResult.Success(1)
    var createCalls = 0
    var updateCalls = 0
    val candidateSettlementIds = mutableListOf<Long?>()
    private val detail =
        SettlementDetail(
            item = SettlementItem(13, 9, "정산자", true, 2, 0, null),
            account = SettlementAccount(SettlementBank.TOSS, "123456", "정산자"),
            totalAmount = 1000,
            perPersonAmount = 500,
            debtorCount = 1,
            paidCount = 0,
            recipientUserIds = setOf(2),
            photos = emptyList(),
            revision = 1,
        )

    override suspend fun fetchEdit(
        afterpartyId: Long,
        settlementId: Long,
    ) = YappResult.Success(detail)

    override suspend fun fetchCandidates(
        afterpartyId: Long,
        settlementId: Long?,
    ): YappResult<List<SettlementCandidate>, AfterpartyFailure> {
        candidateSettlementIds.add(settlementId)
        candidateFailure?.let { return YappResult.Failure(it) }
        return YappResult.Success(listOf(SettlementCandidate(2, "대상자", null, null)))
    }

    override suspend fun uploadPhoto(
        afterpartyId: Long,
        settlementId: Long?,
        filename: String,
        contentType: String,
        bytes: ByteArray,
    ) = uploadResult

    override suspend fun createSettlement(
        afterpartyId: Long,
        draft: SettlementDraft,
    ): YappResult<SettlementDetail, AfterpartyFailure> {
        createCalls++
        createFailure?.let { return YappResult.Failure(it) }
        return YappResult.Success(detail)
    }

    override suspend fun updateSettlement(
        afterpartyId: Long,
        settlementId: Long,
        expectedRevision: Long,
        draft: SettlementDraft,
    ): YappResult<SettlementDetail, AfterpartyFailure> {
        updateCalls++
        return YappResult.Success(detail)
    }

    override suspend fun fetchSettlements(
        afterpartyId: Long,
        cursor: String?,
    ): Nothing = error("Not used by the editor")

    override suspend fun fetchSettlement(
        afterpartyId: Long,
        settlementId: Long,
    ): Nothing = error("Not used by the editor")

    override suspend fun updatePayment(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
    ): Nothing = error("Not used by the editor")

    override suspend fun fetchSummary(
        afterpartyId: Long,
        settlementId: Long,
    ): Nothing = error("Not used by the editor")

    override suspend fun fetchRecipients(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
        cursor: String?,
    ): Nothing = error("Not used by the editor")
}
