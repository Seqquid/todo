package com.example.todo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.todo.model.Task

@Entity(tableName = "tasks")
data class TaskEntity(
        @PrimaryKey val id: String,
        val title: String,
        val description: String,
        val isCompleted: Boolean
) {
    fun toTask(): Task {
        return Task(
                id = id,
                title = title,
                description = description,
                isCompleted = isCompleted
        )
    }
}