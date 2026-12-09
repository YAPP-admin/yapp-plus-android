package com.yapp.plus.feature.community.afterparty.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.afterparty.AfterpartyDetail
import com.yapp.plus.domain.afterparty.AfterpartyPerson
import com.yapp.plus.domain.afterparty.AfterpartyResponse
import com.yapp.plus.domain.afterparty.AfterpartySchedule
import com.yapp.plus.domain.afterparty.AfterpartyState
import com.yapp.plus.domain.afterparty.SettlementItem
import com.yapp.plus.domain.afterparty.SettlementPaymentStatus
import com.yapp.plus.domain.afterparty.SettlementSummary
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.feature.community.afterparty.model.AfterpartyScreenState
import java.time.Instant

private val schedule =
    AfterpartySchedule(
        Instant.parse("2099-03-21T09:30:00Z"),
        "03.21 [토] 18:30",
        Instant.parse("2099-03-20T14:59:00Z"),
        "03.20 [금] 23:59",
    )
private val party =
    AfterpartyDetail(
        1,
        "OT 뒤풀이",
        "OT가 끝나고 다 같이 저녁 먹어요.",
        schedule,
        AfterpartyState.OPEN,
        AfterpartyResponse.UNANSWERED,
        null,
    )
private val attendingParty = party.copy(response = AfterpartyResponse.ATTENDING)
private val row = SettlementItem(3, 1, "김야뿌", false, 3, 24_000, SettlementPaymentStatus.UNPAID)
private val ownerRow = row.copy(id = 4, isCreator = true, paymentStatus = null)
private val ownerSummary = SettlementSummary(48_000, 24_000, 2, 1)

@Preview(showBackground = true)
@Composable
private fun AfterpartyEmptySettlementSectionPreview() =
    YappTheme {
        AfterpartySettlementSection(
            state = AfterpartyScreenState(settlements = YappResult.Success(emptyList())),
            onSettlementClick = {},
        )
    }

@Preview(showBackground = true)
@Composable
private fun AfterpartySettlementSectionPreview() =
    YappTheme {
        AfterpartySettlementSection(
            state =
                AfterpartyScreenState(
                    settlements = YappResult.Success(listOf(ownerRow, row)),
                    ownerSummaries = mapOf(ownerRow.id to ownerSummary),
                ),
            onSettlementClick = {},
        )
    }

@Preview(showBackground = true)
@Composable
private fun FinishedAfterpartySettlementPreview() =
    YappTheme {
        FinishedAfterpartySettlement(
            detail = attendingParty.copy(state = AfterpartyState.ENDED),
            state =
                AfterpartyScreenState(
                    settlements = YappResult.Success(listOf(ownerRow, row)),
                    ownerSummaries = mapOf(ownerRow.id to ownerSummary),
                ),
            onAddSettlement = {},
            onSettlementClick = {},
        )
    }

@Preview(showBackground = true)
@Composable
private fun SettlementCreatedSnackbarPreview() =
    YappTheme {
        SettlementCreatedSnackbar(
            text = "31명에게 정산을 요청했어요",
            actionText = "확인",
            onConfirm = {},
        )
    }

@Preview(showBackground = true)
@Composable
private fun AddSettlementActionPreview() = YappTheme { AddSettlementAction {} }

@Preview(showBackground = true)
@Composable
private fun AfterpartyAttendeesSectionPreview() =
    YappTheme {
        AfterpartyAttendeesSection(
            detail = attendingParty,
            state = AfterpartyScreenState(attendees = YappResult.Success(emptyList<AfterpartyPerson>())),
        )
    }

@Preview(showBackground = true)
@Composable
private fun AfterpartyInformationPreview() = YappTheme { AfterpartyInformation(party) }

@Preview(showBackground = true)
@Composable
private fun AfterpartyContentPreview() = YappTheme { AfterpartyContent(party, false, {}) {} }

@Preview(name = "Afterparty response edit", widthDp = 393, heightDp = 852)
@Composable
private fun AfterpartyVoteEditSheetPreview() {
    YappTheme {
        AfterpartyVoteEditSheet(
            selected = AfterpartyResponse.NOT_ATTENDING,
            currentResponse = AfterpartyResponse.ATTENDING,
            submitting = false,
            failure = null,
            onSelected = {},
            onSubmit = {},
            onDismiss = {},
        )
    }
}

@Preview(name = "Afterparty response summary", widthDp = 353)
@Composable
private fun AfterpartyResponseSummaryPreview() {
    YappTheme { AfterpartyResponseSummary(AfterpartyResponse.ATTENDING) }
}

@Preview(name = "Afterparty voting guidance", widthDp = 353)
@Composable
private fun AfterpartyVoteGuidancePreview() {
    YappTheme { AfterpartyVoteGuidance("기한이 지났어요. 변경은 운영진에게 문의해 주세요.") }
}

@Preview(name = "Vote edit warning", widthDp = 337, showBackground = true)
@Composable
private fun AfterpartyVoteEditWarningPreview() {
    YappTheme { AfterpartyVoteEditWarning() }
}

@Preview(name = "Attending vote confirmation", widthDp = 393, heightDp = 852)
@Composable
private fun AttendingVoteConfirmationPreview() =
    YappTheme {
        AfterpartyVoteConfirmationDialog(AfterpartyResponse.ATTENDING, {}, {})
    }

@Preview(name = "Absent vote confirmation", widthDp = 393, heightDp = 852)
@Composable
private fun AbsentVoteConfirmationPreview() =
    YappTheme {
        AfterpartyVoteConfirmationDialog(AfterpartyResponse.NOT_ATTENDING, {}, {})
    }
