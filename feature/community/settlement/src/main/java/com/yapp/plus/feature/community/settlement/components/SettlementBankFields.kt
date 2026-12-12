package com.yapp.plus.feature.community.settlement.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheet
import com.yapp.plus.core.designsystem.components.popup.YappBottomSheetVariant
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.feature.community.R
import com.yapp.plus.feature.community.settlement.model.SettlementEditorState
import com.yapp.plus.core.designsystem.R as DesignSystemR

private const val BANK_FIELD_WEIGHT = 140f
private const val ACCOUNT_NUMBER_FIELD_WEIGHT = 213f

@Composable
internal fun SettlementAccountFields(
    state: SettlementEditorState,
    enabled: Boolean,
    onEdit: ((SettlementEditorState) -> SettlementEditorState) -> Unit,
) {
    var selectingBank by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettlementFormHeading(DesignSystemR.string.community_bank_account)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SettlementBankField(
                bank = state.bank,
                enabled = enabled,
                modifier = Modifier.weight(BANK_FIELD_WEIGHT),
                onClick = {
                    focusManager.clearFocus()
                    selectingBank = true
                },
            )
            SettlementFormInput(
                value = state.number,
                label = stringResource(DesignSystemR.string.community_account),
                enabled = enabled,
                modifier = Modifier.weight(ACCOUNT_NUMBER_FIELD_WEIGHT),
                keyboardType = KeyboardType.Phone,
                onChange = { value ->
                    val number =
                        value
                            .filter { char -> char in '0'..'9' || char == '-' }
                            .take(SettlementDraft.MAX_ACCOUNT_NUMBER_LENGTH)
                    onEdit { it.copy(number = number) }
                },
            )
        }
        SettlementFormInput(
            value = state.holder,
            label = stringResource(DesignSystemR.string.community_holder),
            enabled = enabled,
            onChange = { value -> onEdit { it.copy(holder = value) } },
        )
        SettlementFormGuide(DesignSystemR.string.community_account_guide)
    }
    if (selectingBank && enabled) {
        SettlementBankSheet(
            onClose = { selectingBank = false },
            onSelect = { bank ->
                onEdit { it.copy(bank = bank) }
                selectingBank = false
            },
        )
    }
}

@Composable
internal fun SettlementBankField(
    bank: SettlementBank?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    YappClickableSurface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = YappMainColor.surface,
        border = BorderStroke(1.dp, YappMainColor.border),
        modifier = modifier,
    ) {
        Row(
            Modifier.heightIn(min = 52.dp).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            YappText(
                text = bank?.let { editorBankLabel(it) } ?: stringResource(DesignSystemR.string.community_bank),
                style = YappTypography.scaleT5Regular,
                color = if (bank == null) YappMainColor.textFaint else YappMainColor.textPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Image(
                painter = painterResource(R.drawable.settlement_chevron_down),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                colorFilter = ColorFilter.tint(YappMainColor.textSecondary),
            )
        }
    }
}

private val preferredBanks =
    listOf(
        SettlementBank.TOSS,
        SettlementBank.KAKAO,
        SettlementBank.KB_KOOKMIN,
        SettlementBank.SHINHAN,
        SettlementBank.WOORI,
        SettlementBank.HANA,
        SettlementBank.NH,
        SettlementBank.IBK,
        SettlementBank.K_BANK,
        SettlementBank.MG,
    )
private val availableBanks = preferredBanks + SettlementBank.entries.filterNot { it in preferredBanks }

@Composable
internal fun SettlementBankSheet(
    onClose: () -> Unit,
    onSelect: (SettlementBank) -> Unit,
) {
    YappBottomSheet(
        onDismissRequest = onClose,
        onConfirm = {},
        onDismiss = onClose,
        showHandle = true,
        title = null,
        body = null,
        confirmText = null,
        dismissText = null,
        variant = YappBottomSheetVariant.Home,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            YappText(
                stringResource(DesignSystemR.string.community_bank),
                YappTypography.scaleT7Bold,
                YappMainColor.textPrimary,
            )
            LazyColumn(Modifier.heightIn(max = 520.dp)) {
                items(availableBanks) { bank ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .noRippleClickable { onSelect(bank) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        YappText(editorBankLabel(bank), YappTypography.scaleT5Regular, YappMainColor.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
internal fun editorBankLabel(bank: SettlementBank): String {
    val index = preferredBanks.indexOf(bank)
    return if (index >= 0) stringArrayResource(DesignSystemR.array.community_editor_banks)[index] else bankLabel(bank)
}
