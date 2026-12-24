package com.yapp.plus.feature.home.team.verifications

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
fun TeamVerificationsBanner(onClick: () -> Unit) {
    val viewModel: TeamVerificationsBannerViewModel = hiltViewModel()
    val visible by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    if (visible) {
        YappActionBanner(
            title = stringResource(R.string.home_team_verification_banner_title),
            actionText = stringResource(R.string.home_team_verification_banner_action),
            onClick = onClick,
        )
    }
}
