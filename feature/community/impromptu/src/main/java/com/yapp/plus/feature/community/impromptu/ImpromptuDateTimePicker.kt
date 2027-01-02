package com.yapp.plus.feature.community.impromptu

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.yapp.plus.domain.impromptu.model.ImpromptuCreationRules
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent.Picker
import java.time.LocalDate
import java.time.LocalTime

@Composable
internal fun ImpromptuDateTimePicker(
    target: Picker,
    state: ImpromptuCreateState,
    onDate: (LocalDate) -> Unit,
    onTime: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    DisposableEffect(target) {
        val dialog =
            if (target == Picker.StartsDate || target == Picker.DeadlineDate) {
                val date =
                    (if (target == Picker.StartsDate) state.startsDate else state.deadlineDate)
                        ?: LocalDate.now(ImpromptuCreationRules.timeZone)
                DatePickerDialog(
                    context,
                    { _, year, month, day -> onDate(LocalDate.of(year, month + 1, day)) },
                    date.year,
                    date.monthValue - 1,
                    date.dayOfMonth,
                )
            } else {
                val time =
                    (if (target == Picker.StartsTime) state.startsTime else state.deadlineTime)
                        ?: LocalTime.now(ImpromptuCreationRules.timeZone)
                TimePickerDialog(
                    context,
                    { _, hour, minute -> onTime(LocalTime.of(hour, minute)) },
                    time.hour,
                    time.minute,
                    true,
                )
            }
        dialog.setOnDismissListener { onDismiss() }
        dialog.show()
        onDispose {
            dialog.setOnDismissListener(null)
            dialog.dismiss()
        }
    }
}
