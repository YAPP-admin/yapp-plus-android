package com.yapp.plus.feature.community.settlement.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleToggleable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappSettlementColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.community.candidates.components.SettlementCheckIcon
import com.yapp.plus.feature.community.settlement.model.SettlementEditorState
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import com.yapp.plus.core.designsystem.R as DesignSystemR

private const val SETTLEMENT_DECIMAL_PLACES = 3

@Composable
internal fun SettlementTotalField(
    state: SettlementEditorState,
    enabled: Boolean,
    onEdit: ((SettlementEditorState) -> SettlementEditorState) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettlementFormHeading(DesignSystemR.string.community_total_amount)
        SettlementFormInput(
            value = state.totalText,
            label = stringResource(DesignSystemR.string.community_total_amount),
            placeholder = stringResource(DesignSystemR.string.community_total_amount_placeholder),
            enabled = enabled,
            isAmount = true,
            showsWon = state.totalText.isNotEmpty(),
            keyboardType = KeyboardType.Number,
            onChange = { value -> onEdit { it.copy(totalText = value.filter(Char::isDigit)) } },
        )
    }
}

@Composable
internal fun SettlementPerPersonField(
    state: SettlementEditorState,
    enabled: Boolean,
    onEdit: ((SettlementEditorState) -> SettlementEditorState) -> Unit,
) {
    var showsDecimal by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettlementFormHeading(DesignSystemR.string.community_per_person)
        SettlementFormInput(
            value = state.amountText,
            label = stringResource(DesignSystemR.string.community_per_person),
            placeholder = "",
            enabled = enabled,
            isAmount = true,
            showsWon = true,
            keyboardType = KeyboardType.Number,
            onChange = { value -> onEdit { it.copy(amountOverride = value.filter(Char::isDigit)) } },
        )
        SettlementSplitSummary(state, showsDecimal)
        Row(
            modifier =
                Modifier.noRippleToggleable(
                    value = showsDecimal,
                    enabled = true,
                    role = Role.Checkbox,
                    onValueChange = { showsDecimal = it },
                ),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettlementCheckIcon(showsDecimal)
            YappText(
                text = stringResource(DesignSystemR.string.community_show_decimal),
                style = YappTypography.scaleT4Regular,
                color = YappMainColor.textSubtle,
            )
        }
    }
}

@Composable
internal fun SettlementSplitSummary(
    state: SettlementEditorState,
    showsDecimal: Boolean,
) {
    val total = state.totalText.toLongOrNull()
    val formula =
        if (total == null) {
            stringResource(DesignSystemR.string.community_split_empty)
        } else {
            stringResource(DesignSystemR.string.community_split_formula, money(total), state.peopleCount)
        }
    val amount =
        if (showsDecimal) {
            stringResource(
                DesignSystemR.string.community_money,
                formatDecimalSettlementShare(total ?: 0, state.peopleCount),
            )
        } else {
            money((total ?: 0) / state.peopleCount)
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .background(YappMainColor.brandWeakSurface, RoundedCornerShape(12.dp))
                .border(1.dp, YappSettlementColor.formulaBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        YappText(formula, YappTypography.scaleT4Regular, YappMainColor.brandContrast, Modifier.weight(1f))
        YappText(amount, YappTypography.scaleT6Bold, YappMainColor.brand)
    }
}

internal fun formatDecimalSettlementShare(
    total: Long,
    peopleCount: Int,
): String {
    val amount =
        BigDecimal.valueOf(total).divide(
            BigDecimal.valueOf(peopleCount.toLong()),
            SETTLEMENT_DECIMAL_PLACES,
            RoundingMode.HALF_UP,
        )
    return NumberFormat
        .getNumberInstance(Locale.KOREA)
        .apply {
            minimumFractionDigits = SETTLEMENT_DECIMAL_PLACES
            maximumFractionDigits = SETTLEMENT_DECIMAL_PLACES
        }.format(amount)
}
