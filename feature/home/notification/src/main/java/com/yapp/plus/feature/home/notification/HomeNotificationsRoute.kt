package com.yapp.plus.feature.home.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.domain.notification.model.SettlementNotificationTarget

@Composable
fun HomeNotificationsRoute(
    onBack: () -> Unit,
    onPostClick: (Long) -> Unit,
    onSessionClick: (Long) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onSettlementClick: (SettlementNotificationTarget) -> Unit = {},
) {
    val viewModel: HomeNotificationsViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeNotificationsScreen(
        state = state,
        onBack = onBack,
        onPostClick = onPostClick,
        onSessionClick = onSessionClick,
        onHomeClick = onHomeClick,
        onSettlementClick = onSettlementClick,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
    )
}
