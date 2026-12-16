package com.yapp.plus.feature.community.afterparty

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.afterparty.model.AfterpartyDetail
import com.yapp.plus.domain.afterparty.model.AfterpartyResponse
import com.yapp.plus.domain.afterparty.model.AfterpartySchedule
import com.yapp.plus.domain.afterparty.model.AfterpartyState
import com.yapp.plus.domain.result.YappResult
import com.yapp.plus.domain.settlement.model.SettlementItem
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import com.yapp.plus.domain.settlement.model.SettlementSummary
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
private val row = SettlementItem(3, 1, "김야뿌", false, 3, 24_000, SettlementPaymentStatus.UNPAID)
private val finishedParty =
    party.copy(
        schedule = schedule.copy(startsAt = Instant.parse("2000-03-21T09:30:00Z")),
        state = AfterpartyState.ENDED,
        response = AfterpartyResponse.ATTENDING,
        settlementOpen = true,
    )
private val ownerRow = row.copy(id = 4, isCreator = true, paymentStatus = null)
private val ownerSummary = SettlementSummary(48_000, 24_000, 2, 1)

@Preview(showBackground = true)
@Composable
fun AfterpartyScreenPreview() =
    YappTheme {
        AfterpartyScreen(
            AfterpartyScreenState(detail = YappResult.Success(party), settlements = YappResult.Success(listOf(row))),
            {},
            {},
            {},
            {},
        )
    }

@Preview(showBackground = true, widthDp = 393, heightDp = 740)
@Composable
fun FinishedAfterpartyScreenPreview() =
    YappTheme {
        AfterpartyScreen(
            state =
                AfterpartyScreenState(
                    detail = YappResult.Success(finishedParty),
                    settlements = YappResult.Success(listOf(ownerRow, row)),
                    ownerSummaries = mapOf(ownerRow.id to ownerSummary),
                ),
            onBack = {},
            onSettlementClick = {},
            onAddSettlement = {},
            onVote = {},
        )
    }

@Preview(name = "Afterparty vote header", showBackground = true, widthDp = 361)
@Composable
private fun AfterpartyBannerPreview() = YappTheme { AfterpartyBannerContent(party.title) {} }

@Preview(name = "Voting closed before start", showBackground = true, widthDp = 393, heightDp = 740)
@Composable
private fun SettlementOpenBeforeStartPreview() =
    YappTheme {
        AfterpartyScreen(
            state =
                AfterpartyScreenState(
                    detail =
                        YappResult.Success(
                            party.copy(
                                state = AfterpartyState.CLOSED,
                                settlementOpen = true,
                                hyperlink = "https://example.com/afterparty",
                            ),
                        ),
                    settlements = YappResult.Success(emptyList()),
                ),
            onBack = {},
            onSettlementClick = {},
            onAddSettlement = {},
            onVote = {},
        )
    }
