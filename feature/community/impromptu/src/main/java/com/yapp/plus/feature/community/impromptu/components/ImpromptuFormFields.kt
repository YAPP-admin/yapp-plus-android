package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yapp.plus.core.designsystem.components.input.YappFieldFooter
import com.yapp.plus.core.designsystem.components.input.YappInputState
import com.yapp.plus.core.designsystem.components.input.YappTextField
import com.yapp.plus.core.designsystem.components.input.YappTextFieldVariant
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleToggleable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent.Picker
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateState
import com.yapp.plus.feature.community.impromptu.R
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing
import com.yapp.plus.core.designsystem.theme.YappTypography as Typography

private val TIME_FIELD_WIDTH = 132.dp

@Composable
internal fun ImpromptuFormField(
    label: Int,
    isOptional: Boolean = false,
    content: @Composable () -> Unit,
) {
    val optionalLabel = stringResource(DSR.string.community_optional)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.x2)) {
        Row(
            Modifier.padding(horizontal = Spacing.x0_5),
            horizontalArrangement = Arrangement.spacedBy(Spacing.x1),
        ) {
            YappText(stringResource(label), Typography.scaleT5Bold, YappMainColor.textPrimary)
            if (isOptional) {
                YappText(optionalLabel, Typography.scaleT4Regular, YappMainColor.textSubtle)
            }
        }
        content()
    }
}

@Composable
internal fun ImpromptuFormTextInput(
    value: String,
    hint: Int,
    isEnabled: Boolean,
    isCapacity: Boolean = false,
    errorMessage: String? = null,
    onChange: (String) -> Unit,
) {
    val keyboardType = if (isCapacity) KeyboardType.Number else KeyboardType.Text
    val unit = stringResource(DSR.string.impromptu_people_unit)
    YappTextField(
        value = value,
        onValueChange = onChange,
        placeholder = stringResource(hint),
        variant = YappTextFieldVariant.Form,
        enabled = isEnabled,
        state = if (errorMessage != null) YappInputState.Error else YappInputState.Default,
        modifier = Modifier.semantics { errorMessage?.let { error(it) } },
        inputContentDescription = stringResource(hint),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        trailingIcon = {
            if (isCapacity && value.isNotEmpty()) {
                YappText(unit, Typography.scaleT5Regular, YappMainColor.textSubtle)
            }
        },
    )
    ImpromptuFieldErrorFooter(errorMessage)
}

@Composable
internal fun ImpromptuFieldErrorFooter(message: String?) {
    if (message == null) return
    YappFieldFooter(
        errorText = message,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
internal fun ImpromptuDateTimeRow(
    state: ImpromptuCreateState,
    isDeadline: Boolean,
    onEvent: (ImpromptuCreateEvent) -> Unit,
    errorMessage: String? = null,
) {
    val date = if (isDeadline) state.deadlineDate else state.startsDate
    val time = if (isDeadline) state.deadlineTime else state.startsTime
    val hasTime = isDeadline || !state.isTimeUndecided
    Row(
        modifier = Modifier.semantics { errorMessage?.let { error(it) } },
        horizontalArrangement = Arrangement.spacedBy(Spacing.x2),
    ) {
        ImpromptuPickerField(
            date?.format(AppDateFormatter.yearMonthDayDotDayOfWeek),
            DSR.string.impromptu_select_date,
            state.isEditable && state.isScheduleEditable,
            if (isDeadline) Picker.DeadlineDate else Picker.StartsDate,
            onEvent,
            Modifier.weight(1f),
            isError = errorMessage != null,
        )
        ImpromptuPickerField(
            time?.takeIf { hasTime }?.format(AppDateFormatter.timeHourMinute),
            DSR.string.impromptu_select_time,
            state.isEditable && state.isScheduleEditable && hasTime,
            if (isDeadline) Picker.DeadlineTime else Picker.StartsTime,
            onEvent,
            Modifier.width(TIME_FIELD_WIDTH * LocalDensity.current.fontScale),
            isError = errorMessage != null,
        )
    }
}

@Composable
internal fun ImpromptuPickerField(
    value: String?,
    hint: Int,
    isEnabled: Boolean,
    picker: Picker,
    onEvent: (ImpromptuCreateEvent) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    val description = stringResource(picker.description)
    YappClickableSurface(
        onClick = { onEvent(ImpromptuCreateEvent.Pick(picker)) },
        enabled = isEnabled,
        modifier = modifier.semantics { contentDescription = description },
        shape = RoundedCornerShape(YappRadius.r3),
        color = if (isEnabled) YappMainColor.surface else YappMainColor.basement,
        border = BorderStroke(1.dp, if (isError && isEnabled) YappMainColor.critical else YappMainColor.border),
    ) {
        Row(
            Modifier
                .heightIn(min = Spacing.x13)
                .padding(horizontal = Spacing.x4),
            horizontalArrangement = Arrangement.spacedBy(Spacing.x2_5),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            YappText(
                value ?: stringResource(hint),
                Typography.scaleT5Regular,
                when {
                    !isEnabled -> YappMainColor.textDisabled
                    value == null -> YappMainColor.textFaint
                    else -> YappMainColor.textPrimary
                },
                Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            ImpromptuFormIcon(
                R.raw.impromptu_chevron_down,
                Spacing.x5,
                color = if (isEnabled) null else YappMainColor.textDisabled,
            )
        }
    }
}

@Composable
internal fun ImpromptuTimeUndecided(
    isChecked: Boolean,
    isEnabled: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.noRippleToggleable(
            value = isChecked,
            enabled = isEnabled,
            role = Role.Checkbox,
            onValueChange = onChange,
        ),
        horizontalArrangement = Arrangement.spacedBy(Spacing.x1_5),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isChecked) {
            ImpromptuFormIcon(R.raw.impromptu_checked, Spacing.x6)
        } else {
            Box(
                Modifier
                    .size(Spacing.x6)
                    .padding(Spacing.x0_5)
                    .border(1.dp, YappMainColor.border, RoundedCornerShape(YappRadius.r1)),
            )
        }
        YappText(
            stringResource(DSR.string.impromptu_time_later),
            Typography.scaleT4Regular,
            YappMainColor.textSubtle,
        )
    }
}

@Composable
internal fun ImpromptuFormIcon(
    resource: Int,
    size: Dp,
    color: Color? = null,
) = AsyncImage(
    resource,
    contentDescription = null,
    modifier = Modifier.size(size),
    colorFilter = color?.let { ColorFilter.tint(it) },
)
