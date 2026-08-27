package com.example.courses.model

data class DayPlan(
    val dayNumber: Int,
    val planText: String = "eat, sleep, game, repeat",
    val isCompleted: Boolean = false
)