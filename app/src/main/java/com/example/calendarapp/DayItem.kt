package com.example.calendarapp

data class DayItem(
    val year: Int,
    val month: Int,
    val day: Int,
    val inCurrentMonth: Boolean
)