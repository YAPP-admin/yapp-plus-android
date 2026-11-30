package com.yapp.plus.core.designsystem.components.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappSpacing
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(widthDp = 353, showBackground = true)
@Composable
private fun FieldFooterPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        YappFieldFooter(helperText = "30자 이내로 입력해 주세요", characterCount = 5, maxLength = 30)
    }
}

@Preview(widthDp = 353, showBackground = true)
@Composable
private fun FieldPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        YappField(label = "참석 여부", helperText = "해당하는 항목을 선택해 주세요") {
            YappTextArea("", {}, "입력해 주세요")
        }
    }
}

@Preview(widthDp = 393, showBackground = true)
@Composable
private fun TextAreaPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        Column(
            Modifier.padding(YappSpacing.x5),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.x4),
        ) {
            YappTextArea("", {}, "사유를 입력해 주세요", maxLength = 30)
            YappTextArea("교통 지연", {}, "", title = "사유", maxLength = 30, enabled = false)
            YappTextArea("", {}, "사유를 입력해 주세요", errorText = "사유를 입력해 주세요")
        }
    }
}
