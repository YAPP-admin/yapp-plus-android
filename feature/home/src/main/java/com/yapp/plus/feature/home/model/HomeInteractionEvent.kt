package com.yapp.plus.feature.home.model

internal sealed interface HomeInteractionEvent {
    data object ReportCompleted : HomeInteractionEvent
}
