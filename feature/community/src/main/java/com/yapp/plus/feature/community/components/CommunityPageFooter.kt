package com.yapp.plus.feature.community.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.pagination.CursorPageState

@Composable
fun CommunityPageFooter(
    page: CursorPageState,
    onLoadMore: () -> Unit,
    reachedEnd: Boolean = true,
    onRestart: () -> Unit = onLoadMore,
) {
    if (page.hasError) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            TextButton(onClick = if (page.nextCursor == null) onRestart else onLoadMore) {
                YappText(
                    stringResource(R.string.yapp_load_error_retry),
                    YappTypography.scaleT4Medium,
                    YappMainColor.textSecondary,
                )
            }
        }
    } else if (page.nextCursor != null) {
        LaunchedEffect(page.nextCursor, reachedEnd, page.isLoading) {
            if (reachedEnd && !page.isLoading) onLoadMore()
        }
        if (reachedEnd || page.isLoading) CommunityLoading(Modifier.padding(vertical = 8.dp))
    }
}
