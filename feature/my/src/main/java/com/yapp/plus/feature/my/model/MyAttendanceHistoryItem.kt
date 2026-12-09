package com.yapp.plus.feature.my.model

data class MyAttendanceHistoryItem(
    val sessionId: Long,
    val sessionName: String,
    val statuses: List<MyAttendanceStatus>,
)
