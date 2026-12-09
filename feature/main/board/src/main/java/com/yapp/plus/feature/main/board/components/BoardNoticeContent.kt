package com.yapp.plus.feature.main.board.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.main.board.R
import com.yapp.plus.feature.main.board.model.BoardNoticeUiModel
import com.yapp.plus.feature.main.board.model.NoticeUiState
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun <T> BoardNoticeState(
    state: NoticeUiState<T>,
    @StringRes emptyMessage: Int,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    Box(
        modifier.fillMaxWidth(),
        contentAlignment =
            if (state is NoticeUiState.Content) Alignment.TopStart else Alignment.Center,
    ) {
        when (state) {
            NoticeUiState.Unavailable -> BoardEmptyState(message = R.string.board_preparing)
            NoticeUiState.Loading -> CircularProgressIndicator(color = YappMainColor.brand)
            NoticeUiState.Empty -> BoardEmptyState(message = emptyMessage)
            NoticeUiState.Error -> BoardNoticeError()
            is NoticeUiState.Content -> content(state.value)
        }
    }
}

@Composable
internal fun BoardNoticeCard(
    notice: BoardNoticeUiModel,
    onClick: () -> Unit,
) {
    YappClickableSurface(onClick = onClick, color = YappMainColor.surface) {
        Column(Modifier.fillMaxWidth().padding(vertical = 20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BoardNoticeBadge(notice.category)
                notice.daysUntilDeadline?.let { BoardDeadlineBadge(it) }
            }
            Spacer(Modifier.height(10.dp))
            YappText(
                notice.title,
                YappTypography.scaleT5Bold,
                YappMainColor.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            YappText(
                notice.date,
                YappTypography.scaleT2Medium,
                YappMainColor.textSubtle,
                Modifier.padding(top = 8.dp, bottom = 5.dp),
            )
        }
    }
    HorizontalDivider(color = YappMainColor.divider)
}

@Composable
internal fun BoardNoticeError() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        YappText(
            stringResource(DesignSystemR.string.yapp_load_error_title),
            YappTypography.scaleT5Bold,
            YappMainColor.textPrimary,
        )
        YappText(
            stringResource(DesignSystemR.string.yapp_load_error_description),
            YappTypography.body1NormalRegular,
            YappMainColor.textSecondary,
        )
    }
}
