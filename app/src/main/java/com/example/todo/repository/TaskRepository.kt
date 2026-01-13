package com.example.todo.repository

import com.example.todo.data.TaskDao
import com.example.todo.data.TaskDatabase
import com.example.todo.data.toTask
import com.example.todo.data.toTaskEntity
import com.example.todo.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository private constructor(private val taskDao: TaskDao) {

    companion object {
        @Volatile
        private var instance: TaskRepository? = null

        fun getInstance(): TaskRepository {
            return instance ?: synchronized(this) {
                instance ?: TaskRepository(
                    TaskDatabase.getDatabase().taskDao()
                ).also { instance = it }
            }
        }
    }

    fun getAllTasks(): Flow<List<Task>> =
        taskDao.getAllTasks().map { list -> list.map { it.toTask() } }

    fun getCompletedTasks(): Flow<List<Task>> =
        getTasksByStatus(true)

    fun getActiveTasks(): Flow<List<Task>> =
        getTasksByStatus(false)

    private fun getTasksByStatus(completed: Boolean): Flow<List<Task>> =
        taskDao.getTasksByCompletionStatus(completed).map { list ->
            list.map { it.toTask() }
        }

    suspend fun insertTask(task: Task) {
        taskDao.insertTask(task.toTaskEntity())
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toTaskEntity())
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTaskById(task.id) // используем только delete by ID
    }

    suspend fun deleteTaskById(id: String) {
        taskDao.deleteTaskById(id)
    }
}