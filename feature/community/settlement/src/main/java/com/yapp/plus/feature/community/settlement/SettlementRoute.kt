package com.yapp.plus.feature.community.settlement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.modifier.WithoutRipple
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.result.valueOrNull
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.model.SettlementPhoto
import com.yapp.plus.feature.community.components.CommunityError
import com.yapp.plus.feature.community.components.CommunityLoading
import com.yapp.plus.feature.community.settlement.components.ProtectedPhoto
import com.yapp.plus.feature.community.settlement.components.SettlementOwner
import com.yapp.plus.feature.community.settlement.components.SettlementPaymentContent
import com.yapp.plus.feature.community.settlement.model.SettlementScreenState
import java.time.Instant

@Composable
fun SettlementRoute(
    afterpartyId: Long,
    settlementId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val vm: SettlementViewModel = hiltViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val reload = { vm.load(afterpartyId, settlementId) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { reload() }
    SettlementScreen(
        state,
        onBack,
        onEdit,
        vm::selectFilter,
        vm::updatePayment,
        reload,
        vm::dismissPaymentNotice,
        vm::loadMorePeople,
        vm::loadMorePayments,
    )
}

@Composable
internal fun SettlementScreen(
    state: SettlementScreenState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onFilter: (SettlementPaymentStatus) -> Unit,
    onPayment: (Long, SettlementPaymentStatus) -> Unit,
    onReload: () -> Unit,
    onDismissPaymentNotice: () -> Unit = {},
    onLoadMorePeople: () -> Unit = {},
    onLoadMorePayments: () -> Unit = {},
) {
    val isCreator =
        state.detail
            .valueOrNull()
            ?.item
            ?.isCreator == true
    val title = if (isCreator) R.string.community_settlement_state else R.string.community_my_settlements
    Column(Modifier.fillMaxSize().background(YappMainColor.surface)) {
        YappDetailHeader(stringResource(title), stringResource(R.string.community_back), onBack)
        when (val detail = state.detail) {
            null -> CommunityLoading()
            is YappResult.Failure -> Box(Modifier.padding(20.dp)) { CommunityError(detail.reason) }
            is YappResult.Success ->
                if (isCreator) {
                    SettlementOwner(state, onEdit, onFilter, onReload, onLoadMorePeople)
                } else {
                    SettlementPaymentContent(
                        state,
                        detail.value,
                        onPayment,
                        onReload,
                        onDismissPaymentNotice,
                        onLoadMorePayments,
                    )
                }
        }
    }
}

@Composable
internal fun SettlementReceiptViewer(
    photos: List<SettlementPhoto>,
    selected: Long?,
    onDismiss: () -> Unit,
) {
    val image = photos.firstOrNull { it.id == selected }?.activeUrl(Instant.now())
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.community_proofs)) },
        text = {
            if (image == null) {
                CommunityError()
            } else {
                ProtectedPhoto(
                    image,
                    Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 420.dp),
                    ContentScale.Fit,
                )
            }
        },
        confirmButton = {
            WithoutRipple {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.community_confirm)) }
            }
        },
    )
}
