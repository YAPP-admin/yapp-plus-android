package com.yapp.plus.core.designsystem.components.main

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Preview(widthDp = 393)
@Composable
fun HomeTopBarPreview() {
    YappTheme { YappHomeDetailHeader(stringResource(DesignSystemR.string.attendance_home_notifications), {}) }
}

@Preview(widthDp = 361, heightDp = 253)
@Composable
fun HomeEmptyStatePreview() {
    YappTheme { YappHomeEmptyState(stringResource(DesignSystemR.string.home_notices_empty)) }
}
