package com.yapp.plus.core.designsystem.components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.designsystem.theme.YappSpacing
import com.yapp.plus.core.designsystem.theme.YappTypography

/** Input length and business validation are owned by the caller. */
@Composable
fun YappTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    size: YappTextAreaSize = YappTextAreaSize.Large,
    state: YappInputState = YappInputState.Default,
    maxLength: Int? = null,
    enabled: Boolean = true,
    required: Boolean = false,
    readOnly: Boolean = false,
    helperText: String? = null,
    errorText: String? = null,
    minHeight: Dp = if (size == YappTextAreaSize.Large) 94.dp else 82.dp,
    characterCount: Int = value.length,
    inputContentDescription: String? = title,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val isError = state == YappInputState.Error || errorText != null
    val borderColor =
        when {
            !enabled -> YappMainColor.border
            isError -> YappMainColor.critical
            focused || state == YappInputState.Active -> YappMainColor.textPrimary
            else -> YappMainColor.border
        }
    val textColor = if (enabled) YappMainColor.textPrimary else YappMainColor.textDisabled
    val shape =
        RoundedCornerShape(if (size == YappTextAreaSize.Large) YappRadius.r3 else YappRadius.r2)
    val textStyle =
        if (size == YappTextAreaSize.Large) {
            YappTypography.scaleT5Regular
        } else {
            YappTypography.scaleT4Regular
        }
    val horizontalPadding = if (size == YappTextAreaSize.Large) YappSpacing.x4 else YappSpacing.x3_5
    val verticalPadding = if (size == YappTextAreaSize.Large) YappSpacing.x3_5 else YappSpacing.x3
    val background = if (!enabled || readOnly) YappMainColor.basement else YappMainColor.surface
    val strokeWidth =
        if (enabled && (focused || state == YappInputState.Active || isError)) 2.dp else 1.dp
    val placeholderColor = if (enabled) YappMainColor.textFaint else YappMainColor.textDisabled
    val selectionColors = LocalTextSelectionColors.current
    Box(modifier) {
        YappField(
            label = title,
            helperText = helperText,
            errorText = errorText,
            characterCount = characterCount.takeIf { maxLength != null },
            maxLength = maxLength,
            invalid = isError,
        ) {
            CompositionLocalProvider(
                LocalTextSelectionColors provides
                    TextSelectionColors(textColor, selectionColors.backgroundColor),
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = minHeight)
                            .border(strokeWidth, borderColor, shape)
                            .background(background, shape)
                            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
                            .semantics { inputContentDescription?.let { contentDescription = it } },
                    enabled = enabled,
                    readOnly = readOnly,
                    minLines = 3,
                    interactionSource = interactionSource,
                    textStyle = textStyle.copy(color = textColor),
                    cursorBrush = SolidColor(YappMainColor.textPrimary),
                    decorationBox = { input ->
                        Box {
                            if (value.isEmpty()) {
                                YappText(
                                    placeholder,
                                    textStyle,
                                    placeholderColor,
                                )
                            }
                            input()
                        }
                    },
                )
            }
        }
        if (required) RequiredBadge()
    }
}
