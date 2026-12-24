package com.yapp.plus.feature.community.afterparty

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.banner.YappActionBanner

@Composable
fun AfterpartyBanner(onAfterpartyClick: (Long) -> Unit) {
    val viewModel: AfterpartyBannerViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    uiState.party?.let { item ->
        AfterpartyBannerContent(item.title) { onAfterpartyClick(item.id) }
    }
}

@Composable
internal fun AfterpartyBannerContent(
    title: String,
    onClick: () -> Unit,
) {
    YappActionBanner(
        title = title,
        actionText = stringResource(R.string.community_vote),
        onClick = onClick,
    )
}
