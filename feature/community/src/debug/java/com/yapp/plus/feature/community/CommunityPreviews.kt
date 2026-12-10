package com.yapp.plus.feature.community

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.feature.community.components.CommunityError
import com.yapp.plus.feature.community.components.CommunityLoading
import com.yapp.plus.feature.community.components.CommunityPerson
import com.yapp.plus.feature.community.components.afterpartyPreviewItems
import com.yapp.plus.feature.community.components.afterpartyPreviewTime
import com.yapp.plus.feature.community.model.CommunityListState
import com.yapp.plus.feature.community.model.LoadingIndicator
import com.yapp.plus.core.designsystem.R as DesignSystemR

private val person = AfterpartyPerson(2, "박야뿌", "1팀", null, false)

@Preview(showBackground = true, widthDp = 393, heightDp = 690)
@Composable
fun CommunityListPreview() =
    YappTheme {
        CommunityList(
            state = CommunityListState(items = afterpartyPreviewItems, loading = null),
            onFilter = {},
            onRefresh = {},
            onMore = {},
            onAfterpartyClick = {},
            now = afterpartyPreviewTime,
        )
    }

@Preview(showBackground = true, widthDp = 393, heightDp = 690)
@Composable
fun CommunityListLoadingPreview() =
    YappTheme {
        CommunityList(
            state =
                CommunityListState(
                    items = emptyList(),
                    filter = AfterpartyFilter.ALL,
                    loading = LoadingIndicator.List,
                ),
            onFilter = {},
            onRefresh = {},
            onMore = {},
            onAfterpartyClick = {},
            now = afterpartyPreviewTime,
        )
    }

@Preview(showBackground = true, widthDp = 393, heightDp = 690)
@Composable
fun CommunityListEmptyOpenPreview() =
    YappTheme {
        CommunityList(
            state = CommunityListState(items = emptyList(), filter = AfterpartyFilter.OPEN, loading = null),
            onFilter = {},
            onRefresh = {},
            onMore = {},
            onAfterpartyClick = {},
            now = afterpartyPreviewTime,
        )
    }

@Preview(showBackground = true, widthDp = 393, heightDp = 690)
@Composable
fun CommunityListEmptyClosedPreview() =
    YappTheme {
        CommunityList(
            state = CommunityListState(items = emptyList(), filter = AfterpartyFilter.CLOSED, loading = null),
            onFilter = {},
            onRefresh = {},
            onMore = {},
            onAfterpartyClick = {},
            now = afterpartyPreviewTime,
        )
    }

@Preview(showBackground = true)
@Composable
private fun CommunityPersonPreview() = YappTheme { CommunityPerson(person) }

@Preview(showBackground = true)
@Composable
private fun CommunityHeaderPreview() =
    YappTheme {
        YappDetailHeader("참석 여부", stringResource(DesignSystemR.string.community_back), onBack = {})
    }

@Preview(showBackground = true)
@Composable
private fun CommunityErrorPreview() = YappTheme { CommunityError() }

@Preview(showBackground = true)
@Composable
private fun CommunityLoadingPreview() = YappTheme { CommunityLoading() }

@Preview(showBackground = true)
@Composable
private fun CommunityTypographyPreview() =
    YappTheme {
        Column {
            YappText("뒤풀이", YappTypography.scaleT6Bold, YappMainColor.textPrimary)
            YappText("03.21 [토] 18:30", YappTypography.scaleT3Medium, YappMainColor.textSecondary)
        }
    }
