package com.myapplication.domain

import com.myapplication.Category
import java.time.LocalDate

data class Task(
    val localId: Int = 0,
    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val category: Category,
    val done: Boolean,
    val sortOrder: Int = 0
)
