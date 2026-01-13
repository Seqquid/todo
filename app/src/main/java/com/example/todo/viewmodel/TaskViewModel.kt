package com.example.todo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.data.TaskDatabase
import com.example.todo.model.Task
import com.example.todo.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {
    private val _allTasksList = MutableStateFlow<List<Task>>(emptyList())
    val allTasksList: StateFlow<List<Task>> = _allTasksList.asStateFlow()

    private val _currentTasksList = MutableStateFlow<List<Task>>(emptyList())
    val currentTasksList: StateFlow<List<Task>> = _currentTasksList.asStateFlow()

    private val _completedTasksList = MutableStateFlow<List<Task>>(emptyList())
    val completedTasksList: StateFlow<List<Task>> = _completedTasksList.asStateFlow()

    private val _selectedFilterState = MutableStateFlow(TaskFilter.CURRENT)
    val selectedFilterState: StateFlow<TaskFilter> = _selectedFilterState.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            repository.getAllTasks().collect { tasks ->
                _allTasksList.value = tasks
                updateFilteredTasks()
            }
        }
    }

    private fun updateFilteredTasks() {
        when (_selectedFilterState.value) {
            TaskFilter.CURRENT -> {
                _currentTasksList.value = _allTasksList.value.filter { task -> !task.isCompleted }
            }
            TaskFilter.COMPLETED -> {
                _completedTasksList.value = _allTasksList.value.filter { task -> task.isCompleted }
            }
        }
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            repository.insertTask(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updatedTask = task.copy(isCompleted = !task.isCompleted)
            repository.updateTask(updatedTask)
        }
    }

    fun selectFilter(filter: TaskFilter) {
        _selectedFilterState.value = filter
        updateFilteredTasks()
    }

    fun getTaskById(id: String): Task? {
        return _allTasksList.value.find { it.id == id }
    }
}

enum class TaskFilter {
    CURRENT, COMPLETED
}