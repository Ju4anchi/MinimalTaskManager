package com.myapplication.data.remote

import com.myapplication.Category
import com.squareup.moshi.Json

data class TaskDto(
    @Json(name = "_id")
    val id: String? = null,

    val title: String,
    val description: String,
    val dueDate: String,
    val category: Category,
    val done: Boolean,
    val sortOrder: Int = 0
)
