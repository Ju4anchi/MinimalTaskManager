package com.myapplication

import com.myapplication.domain.Task

//Represent headers (Header) and tasks (TaskItem) as different types in a single list.
sealed class TaskListItem {

    data class Header(val category: Category) : TaskListItem()

    data class TaskItem(val task: Task) : TaskListItem()
}
