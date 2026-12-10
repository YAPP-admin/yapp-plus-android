package com.yapp.plus.feature.community.settlement

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.domain.afterparty.model.AfterpartyPerson
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.settlement.model.SettlementBank
import com.yapp.plus.domain.settlement.model.SettlementPhoto
import com.yapp.plus.feature.community.settlement.components.SettlementAccountFields
import com.yapp.plus.feature.community.settlement.components.SettlementBankField
import com.yapp.plus.feature.community.settlement.components.SettlementBankSheet
import com.yapp.plus.feature.community.settlement.components.SettlementCandidateContent
import com.yapp.plus.feature.community.settlement.components.SettlementCandidateHeader
import com.yapp.plus.feature.community.settlement.components.SettlementCandidateRow
import com.yapp.plus.feature.community.settlement.components.SettlementEditorAction
import com.yapp.plus.feature.community.settlement.components.SettlementEditorPhotos
import com.yapp.plus.feature.community.settlement.components.SettlementPerPersonField
import com.yapp.plus.feature.community.settlement.components.SettlementPhotoTile
import com.yapp.plus.feature.community.settlement.components.SettlementPhotoTrigger
import com.yapp.plus.feature.community.settlement.components.SettlementRosterSummary
import com.yapp.plus.feature.community.settlement.components.SettlementSelectedPeople
import com.yapp.plus.feature.community.settlement.components.SettlementSelectedPerson
import com.yapp.plus.feature.community.settlement.components.SettlementSplitSummary
import com.yapp.plus.feature.community.settlement.components.SettlementTotalField
import com.yapp.plus.feature.community.settlement.model.SettlementEditorState

private val designer = AfterpartyPerson(2, "최야뿌", "2팀", UserPosition.DESIGN, false)
private val planner = AfterpartyPerson(3, "박야뿌", "1팀", UserPosition.PM, false)
private val editor =
    SettlementEditorState(
        candidates = listOf(designer, planner),
        selected = setOf(designer.recipientId, planner.recipientId),
        bank = SettlementBank.TOSS,
        number = "1000-1234-5678",
        holder = "이야뿌",
        totalText = "102000",
        photos = listOf(SettlementPhoto(1, null, null), SettlementPhoto(2, null, null)),
        loading = false,
    )
private val emptyEditor =
    SettlementEditorState(candidates = editor.candidates, selected = editor.selected, loading = false)

@Preview(showBackground = true, widthDp = 393, heightDp = 1024)
@Composable
fun SettlementEditorPreview() =
    YappTheme {
        Box(Modifier.systemBarsPadding()) {
            SettlementEditorScreen(editor, false, emptyList(), {}, {}, {}, {}, {}, {})
        }
    }

@Preview(showBackground = true, widthDp = 393, heightDp = 1024)
@Composable
fun EmptySettlementEditorPreview() =
    YappTheme {
        Box(Modifier.systemBarsPadding()) {
            SettlementEditorScreen(emptyEditor, false, emptyList(), {}, {}, {}, {}, {}, {})
        }
    }

@Preview(showBackground = true, widthDp = 393, heightDp = 1024)
@Composable
private fun EditSettlementEditorPreview() =
    YappTheme { SettlementEditorScreen(editor, true, emptyList(), {}, {}, {}, {}, {}, {}) }

@Preview(showBackground = true, widthDp = 361)
@Composable
private fun SettlementRosterSummaryPreview() =
    YappTheme { SettlementRosterSummary(editor, isEmptyForm = false, enabled = true) {} }

@Preview(showBackground = true)
@Composable
private fun SettlementAccountFieldsPreview() = YappTheme { SettlementAccountFields(editor, true) {} }

@Preview(showBackground = true)
@Composable
private fun SettlementEditorPhotosPreview() = YappTheme { SettlementEditorPhotos(editor, emptyList(), {}, {}, {}) }

@Preview(showBackground = true, widthDp = 361)
@Composable
private fun SettlementTotalFieldPreview() = YappTheme { SettlementTotalField(emptyEditor, true) {} }

@Preview(showBackground = true, widthDp = 361)
@Composable
private fun SettlementPerPersonFieldPreview() = YappTheme { SettlementPerPersonField(editor, true) {} }

@Preview(showBackground = true, widthDp = 361)
@Composable
private fun SettlementSplitSummaryPreview() = YappTheme { SettlementSplitSummary(editor, showsDecimal = false) }

@Preview(showBackground = true, widthDp = 361)
@Composable
private fun SettlementDecimalSplitSummaryPreview() =
    YappTheme { SettlementSplitSummary(editor.copy(totalText = "102001"), showsDecimal = true) }

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SettlementCandidateContentPreview() = YappTheme { SettlementCandidateContent(editor, {}, {}) }

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun SettlementCandidateHeaderPreview() = YappTheme { SettlementCandidateHeader(editor, "", {}, {}) }

@Preview(showBackground = true, widthDp = 361)
@Composable
private fun SettlementCandidateRowPreview() =
    YappTheme {
        SettlementCandidateRow(designer.name, designer.teamName, designer.position, true, false) {}
    }

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun SettlementBankSheetPreview() = YappTheme { SettlementBankSheet({}, {}) }

@Preview(showBackground = true, widthDp = 140)
@Composable
private fun SettlementBankFieldPreview() = YappTheme { SettlementBankField(SettlementBank.TOSS, true) {} }

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun SettlementEditorActionPreview() =
    YappTheme {
        Column {
            SettlementEditorAction("정산 요청하기 (2명)", enabled = true) {}
            SettlementEditorAction("정산 요청하기 (2명)", enabled = false) {}
        }
    }

@Preview(showBackground = true)
@Composable
private fun SettlementPhotoTriggerPreview() = YappTheme { SettlementPhotoTrigger(0, true) {} }

@Preview(showBackground = true)
@Composable
private fun SettlementPhotoTilePreview() {
    YappTheme { SettlementPhotoTile(null, isCover = true, editable = true) {} }
}

@Preview(showBackground = true, widthDp = 361)
@Composable
private fun SettlementSelectedPeoplePreview() = YappTheme { SettlementSelectedPeople(editor) {} }

@Preview(showBackground = true)
@Composable
private fun SettlementSelectedPersonPreview() = YappTheme { SettlementSelectedPerson("최야뿌", UserPosition.DESIGN) {} }
