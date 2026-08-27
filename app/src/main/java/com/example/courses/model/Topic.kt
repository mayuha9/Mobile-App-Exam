package com.example.courses.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class Topic(
    @StringRes val stringRes: Int, // <-- Look at this name
    val availableCourses: Int,     // <-- Look at this name
    @DrawableRes val imageRes: Int // <-- Look at this name
)