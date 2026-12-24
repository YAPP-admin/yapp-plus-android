package com.yapp.plus.core.ui.components.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.state.YappLoadError
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.model.AttendanceUiState

@Composable
fun <T> VerificationScreenFrame(
    title: String,
    state: AttendanceUiState<T>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    content: @Composable (T) -> Unit,
) {
    Column(Modifier.fillMaxSize().background(YappMainColor.basement)) {
        YappDetailHeader(
            title,
            stringResource(R.string.community_back),
            onBack,
            Modifier.fillMaxWidth().background(YappMainColor.surface),
        )
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (state) {
                AttendanceUiState.Loading -> CircularProgressIndicator(color = YappMainColor.brand)
                AttendanceUiState.Error -> YappLoadError(onRetry)
                AttendanceUiState.Inactive ->
                    YappText(
                        stringResource(R.string.home_team_verifications_unavailable),
                        YappTypography.scaleT3Medium,
                        YappMainColor.textSubtle,
                    )
                AttendanceUiState.Empty ->
                    YappText(
                        stringResource(R.string.home_team_verifications_empty),
                        YappTypography.scaleT3Medium,
                        YappMainColor.textSubtle,
                    )
                is AttendanceUiState.Content -> content(state.value)
            }
        }
    }
}
