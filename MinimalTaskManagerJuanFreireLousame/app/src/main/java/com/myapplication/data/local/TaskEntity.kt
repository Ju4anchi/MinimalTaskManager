package com.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.myapplication.Category
import java.time.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,

    // id remoto local para sincronizar
    val remoteId: String? = null,

    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val category: Category,
    val done: Boolean,
    val sortOrder: Int = 0
)
