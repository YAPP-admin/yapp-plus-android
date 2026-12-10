package com.yapp.plus.feature.community.settlement.model

import com.yapp.plus.domain.afterparty.model.AfterpartyFailure
import com.yapp.plus.domain.settlement.model.SettlementAccount
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementPhoto

data class SettlementEditorState(
    val candidates: List<SettlementCandidate> = emptyList(),
    val selected: Set<Long> = emptySet(),
    val bank: SettlementBank? = null,
    val number: String = "",
    val holder: String = "",
    val totalText: String = "",
    val amountOverride: String? = null,
    val photos: List<SettlementPhoto> = emptyList(),
    val revision: Long? = null,
    val financialLocked: Boolean = false,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val failure: AfterpartyFailure? = null,
    val blocked: Boolean = false,
    val savedId: Long? = null,
    val savedRecipientCount: Int? = null,
) {
    val peopleCount: Int get() = selected.size + 1

    val amountText: String
        get() = amountOverride ?: totalText.toLongOrNull()?.let { (it / peopleCount).toString() }.orEmpty()

    fun draft(imageIds: List<Long> = photos.map { it.id }): SettlementDraft? {
        val selectedBank = bank ?: return null
        return SettlementDraft(
            account = SettlementAccount(selectedBank, number.trim(), holder.trim()),
            totalAmount = totalText.toLongOrNull() ?: return null,
            perPersonAmount = amountText.toLongOrNull() ?: return null,
            recipientUserIds = selected,
            imageIds = imageIds,
        ).takeIf(SettlementDraft::isValid)
    }
}
