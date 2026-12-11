package com.yapp.plus.feature.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(name = "Required update", showSystemUi = true, widthDp = 393, heightDp = 852)
@Composable
private fun RequiredUpdateDialogPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        SplashContent()
        RequiredUpdateDialog(onUpdate = {})
    }
}
