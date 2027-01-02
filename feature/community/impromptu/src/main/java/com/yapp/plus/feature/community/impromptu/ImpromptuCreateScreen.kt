package com.yapp.plus.feature.community.impromptu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import com.yapp.plus.core.designsystem.components.button.YappButton
import com.yapp.plus.core.designsystem.components.button.YappButtonSize
import com.yapp.plus.core.designsystem.components.button.YappButtonVariant
import com.yapp.plus.core.designsystem.components.input.YappFieldFooter
import com.yapp.plus.core.designsystem.components.input.YappTextArea
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.domain.impromptu.model.ImpromptuCreationRules
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent.Field
import com.yapp.plus.feature.community.impromptu.components.ImpromptuDateTimeRow
import com.yapp.plus.feature.community.impromptu.components.ImpromptuFieldErrorFooter
import com.yapp.plus.feature.community.impromptu.components.ImpromptuFormField
import com.yapp.plus.feature.community.impromptu.components.ImpromptuFormTextInput
import com.yapp.plus.feature.community.impromptu.components.ImpromptuPhotoInput
import com.yapp.plus.feature.community.impromptu.components.ImpromptuTimeUndecided
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing

@Composable
fun ImpromptuCreateScreen(
    state: ImpromptuCreateState,
    onEvent: (ImpromptuCreateEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleError = if (state.errors.title) stringResource(DSR.string.impromptu_title_validation) else null
    val bodyError = if (state.errors.body) stringResource(DSR.string.impromptu_body_validation) else null
    val capacityError = if (state.errors.capacity) stringResource(DSR.string.impromptu_capacity_validation) else null
    val deadlineError =
        when (state.errors.deadline) {
            ImpromptuDeadlineError.Past -> stringResource(DSR.string.impromptu_deadline_past)
            ImpromptuDeadlineError.AfterStartTime -> stringResource(DSR.string.impromptu_deadline_after_start)
            ImpromptuDeadlineError.AfterStartDate -> stringResource(DSR.string.impromptu_deadline_after_date)
            null -> null
        }
    Column(
        modifier
            .fillMaxSize()
            .background(YappMainColor.surface)
            .imePadding(),
    ) {
        YappDetailHeader(
            title =
                stringResource(
                    if (state.isEditMode) DSR.string.impromptu_edit_title else DSR.string.impromptu_create,
                ),
            backDescription = stringResource(DSR.string.gathering_back),
            onBack = { onEvent(ImpromptuCreateEvent.Back) },
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = Spacing.x4,
                    end = Spacing.x4,
                    top = Spacing.x3_5,
                    bottom = Spacing.x4,
                ),
            verticalArrangement = Arrangement.spacedBy(Spacing.x7),
        ) {
            ImpromptuFormField(DSR.string.impromptu_name) {
                ImpromptuFormTextInput(
                    state.title,
                    DSR.string.impromptu_name_hint,
                    state.isEditable,
                    errorMessage = titleError,
                ) { onEvent(ImpromptuCreateEvent.TextChanged(Field.Title, it)) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.x4)) {
                ImpromptuFormField(DSR.string.impromptu_body) {
                    YappTextArea(
                        value = state.body,
                        onValueChange = {
                            onEvent(ImpromptuCreateEvent.TextChanged(Field.Body, it))
                        },
                        placeholder = stringResource(DSR.string.impromptu_body_hint),
                        inputContentDescription = stringResource(DSR.string.impromptu_body),
                        maxLength = ImpromptuCreationRules.MAX_BODY_LENGTH,
                        enabled = state.isEditable,
                        errorText = bodyError,
                        modifier = Modifier.semantics { bodyError?.let { error(it) } },
                    )
                }
                ImpromptuFormField(DSR.string.community_cover_photo) {
                    ImpromptuPhotoInput(state.photoUri, state.isEditable, onEvent, state.existingPhotoUrl)
                    if (state.isEditMode && state.photoUri == null) {
                        YappFieldFooter(helperText = stringResource(DSR.string.impromptu_edit_photo_required))
                    }
                }
            }
            if (state.isEditMode && !state.isScheduleEditable) {
                val reason =
                    if (state.isStarted) {
                        DSR.string.impromptu_edit_started
                    } else {
                        DSR.string.impromptu_edit_locked_schedule
                    }
                YappFieldFooter(helperText = stringResource(reason))
            }
            ImpromptuFormField(DSR.string.impromptu_start_date) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.x2)) {
                    ImpromptuDateTimeRow(state, isDeadline = false, onEvent = onEvent)
                    ImpromptuTimeUndecided(
                        isChecked = state.isTimeUndecided,
                        isEnabled = state.isEditable && state.isScheduleEditable,
                    ) {
                        onEvent(ImpromptuCreateEvent.TimeUndecidedChanged(it))
                    }
                }
            }
            ImpromptuFormField(DSR.string.impromptu_deadline) {
                ImpromptuDateTimeRow(state, isDeadline = true, onEvent = onEvent, errorMessage = deadlineError)
                ImpromptuFieldErrorFooter(deadlineError)
            }
            ImpromptuFormField(DSR.string.impromptu_maximum) {
                ImpromptuFormTextInput(
                    state.capacity,
                    DSR.string.impromptu_maximum_hint,
                    state.isEditable && state.isScheduleEditable,
                    isCapacity = true,
                    errorMessage = capacityError,
                ) { onEvent(ImpromptuCreateEvent.TextChanged(Field.Capacity, it)) }
            }
            ImpromptuFormField(DSR.string.impromptu_chat_link, isOptional = true) {
                ImpromptuFormTextInput(
                    state.openChatUrl,
                    DSR.string.impromptu_chat_hint,
                    state.isEditable,
                ) { onEvent(ImpromptuCreateEvent.TextChanged(Field.OpenChat, it)) }
                YappFieldFooter(
                    helperText = stringResource(DSR.string.impromptu_chat_guide),
                )
            }
        }
        Box {
            HorizontalDivider(color = YappMainColor.divider)
            YappButton(
                text =
                    stringResource(
                        if (state.isEditMode) DSR.string.impromptu_edit_save else DSR.string.impromptu_create,
                    ),
                onClick = { onEvent(ImpromptuCreateEvent.Submit) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.x5, vertical = Spacing.x3),
                variant = YappButtonVariant.BrandAction,
                size = YappButtonSize.MainAction,
                enabled = state.canSubmit && state.isEditable,
            )
        }
    }
}
