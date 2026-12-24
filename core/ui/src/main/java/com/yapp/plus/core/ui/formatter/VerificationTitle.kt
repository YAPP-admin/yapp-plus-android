package com.yapp.plus.core.ui.formatter

private val weekPattern = Regex("""\d+주차""")

fun verificationWeekLabel(title: String): String = weekPattern.find(title)?.value ?: title
