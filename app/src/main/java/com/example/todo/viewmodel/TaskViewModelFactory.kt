package com.example.todo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.todo.data.TaskDatabase
import com.example.todo.repository.TaskRepository

@Suppress("UNCHECKED_CAST")
class TaskViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            val repository = TaskRepository.getInstance()
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Invalid ViewModel class type")
    }
}