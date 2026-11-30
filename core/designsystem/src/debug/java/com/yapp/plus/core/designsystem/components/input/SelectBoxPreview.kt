package com.yapp.plus.core.designsystem.components.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappSpacing
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(widthDp = 353, showBackground = true)
@Composable
private fun SelectBoxPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        Column(verticalArrangement = Arrangement.spacedBy(YappSpacing.x2_5)) {
            YappSelectBox("선택", true, {})
            YappSelectBox("미선택", false, {})
            YappSelectBox("비활성", false, {}, enabled = false)
        }
    }
}
