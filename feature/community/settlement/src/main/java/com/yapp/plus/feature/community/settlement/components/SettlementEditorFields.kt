package com.yapp.plus.feature.community.settlement.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.input.YappTextField
import com.yapp.plus.core.designsystem.components.input.YappTextFieldVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.formatter.GroupedAmountVisualTransformation
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun SettlementFormInput(
    value: String,
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    placeholder: String = label,
    isAmount: Boolean = false,
    showsWon: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit,
) {
    val currency: (@Composable () -> Unit)? =
        if (showsWon) {
            {
                YappText(
                    stringResource(DesignSystemR.string.community_won_unit),
                    YappTypography.scaleT5Regular,
                    YappMainColor.textSubtle,
                )
            }
        } else {
            null
        }
    YappTextField(
        value = value,
        onValueChange = onChange,
        placeholder = placeholder,
        modifier = modifier,
        enabled = enabled,
        variant = YappTextFieldVariant.Form,
        inputContentDescription = label,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        trailingIcon = currency,
        visualTransformation = if (isAmount) GroupedAmountVisualTransformation else VisualTransformation.None,
    )
}

@Composable
internal fun SettlementFormHeading(
    label: Int,
    optional: Boolean = false,
) {
    Row(
        Modifier.padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        YappText(stringResource(label), YappTypography.scaleT5Bold, YappMainColor.textPrimary)
        if (optional) {
            YappText(
                stringResource(DesignSystemR.string.community_optional),
                YappTypography.scaleT4Regular,
                YappMainColor.textSubtle,
            )
        }
    }
}

@Composable
internal fun SettlementFormGuide(label: Int) {
    YappText(
        text = stringResource(label),
        style = YappTypography.scaleT4Regular,
        color = YappMainColor.textSubtle,
        modifier = Modifier.padding(horizontal = 2.dp),
    )
}

@Composable
fun SettlementEditorAction(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column {
        HorizontalDivider(color = YappMainColor.divider)
        YappButton(
            text = text,
            onClick = onClick,
            variant = YappButtonVariant.BrandAction,
            size = YappButtonSize.MainAction,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        )
    }
}
