package com.yapp.plus.feature.home.team.verification.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.feature.home.team.verification.HomeTeamPhotoSelectionActions
import com.yapp.plus.feature.home.team.verification.R
import com.yapp.plus.feature.home.team.verification.model.HomeTeamPhotoSelectionUiState
import com.yapp.plus.feature.home.team.verification.teamPhotoPreviewMembers
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Preview(name = "Team photo guide content", widthDp = 373, showBackground = true)
@Composable
fun TeamPhotoGuideContentPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoGuideContent(
            sessionTimeLabel = stringResource(DesignSystemR.string.home_team_photo_preview_time),
            onChooseFromAlbum = {},
            onTakePhoto = {},
            modifier = Modifier.padding(18.dp),
        )
    }
}

@Preview(name = "Team photo guide instruction", showBackground = true)
@Composable
fun TeamPhotoGuideInstructionPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoGuideInstruction(
            text = stringResource(DesignSystemR.string.home_team_photo_guide_members),
        )
    }
}

@Preview(name = "Team photo guide buttons", widthDp = 337, showBackground = true)
@Composable
fun TeamPhotoGuideActionsPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoGuideActions(onChooseFromAlbum = {}, onTakePhoto = {})
    }
}

@Preview(name = "Team photo image", widthDp = 361, showBackground = true)
@Composable
fun TeamPhotoPreviewPreview() {
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoPreview(painterResource(R.drawable.home_team_photo_preview_placeholder))
    }
}

@Preview(name = "Team photo member row", widthDp = 361, showBackground = true)
@Composable
fun TeamPhotoMemberRowPreview() {
    val member = teamPhotoPreviewMembers().first()
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoMemberRow(member = member, onSelectionChange = {})
    }
}

@Preview(name = "Team photo selection actions", widthDp = 361, showBackground = true)
@Composable
fun TeamPhotoSelectionActionsPreview() {
    val members = teamPhotoPreviewMembers()
    YappTheme(darkTheme = false, dynamicColor = false) {
        HomeTeamPhotoSelectionActions(
            state =
                HomeTeamPhotoSelectionUiState(
                    members = members,
                    canConfirm = true,
                ),
            onConfirm = {},
        )
    }
}
