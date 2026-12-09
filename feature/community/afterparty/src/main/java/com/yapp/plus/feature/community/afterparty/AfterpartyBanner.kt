package com.yapp.plus.feature.community.afterparty

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography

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
    YappClickableSurface(
        onClick = onClick,
        color = YappMainColor.brand,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 10.dp, end = 16.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            YappText(
                text = title,
                style = YappTypography.scaleT3Regular.copy(fontWeight = FontWeight.Bold),
                color = YappMainColor.surface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            YappText(
                text = stringResource(R.string.community_vote),
                style = YappTypography.scaleT2Medium.copy(fontWeight = FontWeight.Normal),
                color = YappMainColor.surface,
                textDecoration = TextDecoration.Underline,
                maxLines = 1,
            )
        }
    }
}
