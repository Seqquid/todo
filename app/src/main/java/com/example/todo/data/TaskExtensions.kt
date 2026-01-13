package com.example.todo.data

import com.example.todo.model.Task

fun com.example.todo.data.TaskEntity.toTask(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted
    )
}

fun Task.toTaskEntity(): com.example.todo.data.TaskEntity {
    return com.example.todo.data.TaskEntity(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted
    )
}