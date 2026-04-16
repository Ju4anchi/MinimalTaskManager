package com.myapplication.data.mapper

import com.myapplication.data.local.TaskEntity
import com.myapplication.data.remote.TaskDto
import com.myapplication.Category
import java.time.LocalDate

//Entity -> Domain
fun TaskEntity.toDomain(): com.myapplication.domain.Task =
    com.myapplication.domain.Task(
        localId = localId,
        title = title,
        description = description,
        dueDate = dueDate,
        category = category,
        done = done,
        sortOrder = sortOrder
    )

//Domain Entity
fun com.myapplication.domain.Task.toEntity(
    remoteId: String? = null   // valor por defecto
): TaskEntity =
    TaskEntity(
        localId = localId,
        remoteId = remoteId,
        title = title,
        description = description,
        dueDate = dueDate,
        category = category,
        done = done,
        sortOrder = sortOrder
    )

// Dto -> Entity (ANTES perdía data)
fun TaskDto.toEntity(localId: Int = 0): TaskEntity =
    TaskEntity(
        localId = localId,
        remoteId = id,
        title = title,
        description = description,
        dueDate = LocalDate.parse(dueDate),
        category = category,
        done = done,
        sortOrder = sortOrder
    )

// Entity -> Dto (ANTES faltaba sortOrder)
fun TaskEntity.toDto(): TaskDto =
    TaskDto(
        id = remoteId,
        title = title,
        description = description,
        category = category,
        done = done,
        dueDate = dueDate.toString(),
        sortOrder = sortOrder
    )
