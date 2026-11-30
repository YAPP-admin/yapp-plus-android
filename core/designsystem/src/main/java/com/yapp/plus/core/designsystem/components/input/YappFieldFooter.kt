package com.yapp.plus.core.designsystem.components.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappSpacing
import com.yapp.plus.core.designsystem.theme.YappTypography

@Composable
fun YappFieldFooter(
    modifier: Modifier = Modifier,
    helperText: String? = null,
    errorText: String? = null,
    characterCount: Int? = null,
    maxLength: Int? = null,
    invalid: Boolean = errorText != null,
) {
    val message = errorText ?: helperText
    val hasCount = characterCount != null && maxLength != null
    if (message == null && !hasCount) return
    val countColor = if (invalid) YappMainColor.critical else YappMainColor.textPrimary

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = YappSpacing.x0_5),
        horizontalArrangement = Arrangement.spacedBy(YappSpacing.x2),
    ) {
        if (message != null) {
            YappText(
                message,
                YappTypography.scaleT4Regular,
                if (errorText != null) YappMainColor.critical else YappMainColor.textSubtle,
                Modifier.weight(1f),
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (characterCount != null && maxLength != null) {
            val count = stringResource(R.string.yapp_field_character_count, characterCount)
            val limit = stringResource(R.string.yapp_field_character_limit, maxLength)
            Text(
                buildAnnotatedString {
                    withStyle(
                        SpanStyle(color = countColor),
                    ) { append(count) }
                    append(limit)
                },
                style = YappTypography.scaleT4Regular,
                color = if (invalid) YappMainColor.critical else YappMainColor.textSubtle,
            )
        }
    }
}
