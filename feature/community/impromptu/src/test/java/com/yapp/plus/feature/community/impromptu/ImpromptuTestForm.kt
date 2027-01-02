package com.yapp.plus.feature.community.impromptu

import java.time.LocalTime

internal fun ImpromptuCreateViewModel.fillValidForm() {
    onEvent(ImpromptuCreateEvent.TextChanged(ImpromptuCreateEvent.Field.Title, "title"))
    onEvent(ImpromptuCreateEvent.TextChanged(ImpromptuCreateEvent.Field.Body, "body"))
    onEvent(ImpromptuCreateEvent.TextChanged(ImpromptuCreateEvent.Field.Capacity, "30"))
    onEvent(ImpromptuCreateEvent.Pick(ImpromptuCreateEvent.Picker.StartsDate))
    selectDate(ImpromptuCreateEvent.Picker.StartsDate, ImpromptuFeatureFixtures.date)
    onEvent(ImpromptuCreateEvent.Pick(ImpromptuCreateEvent.Picker.DeadlineDate))
    selectDate(ImpromptuCreateEvent.Picker.DeadlineDate, ImpromptuFeatureFixtures.date.minusDays(1))
    onEvent(ImpromptuCreateEvent.Pick(ImpromptuCreateEvent.Picker.DeadlineTime))
    selectTime(ImpromptuCreateEvent.Picker.DeadlineTime, LocalTime.of(23, 0))
}
