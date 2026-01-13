package com.example.todo.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todo.model.Task
import com.example.todo.viewmodel.TaskFilter
import com.example.todo.viewmodel.TaskViewModel
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.stringResource
import com.example.todo.R

@Composable
fun TaskListScreen(
    onAddTask: () -> Unit,
    onEditTask: (String) -> Unit,
    taskViewModel: TaskViewModel = viewModel()
) {
    val currentTasksList by taskViewModel.currentTasksList.collectAsState()
    val completedTasksList by taskViewModel.completedTasksList.collectAsState()
    val selectedFilter by taskViewModel.selectedFilterState.collectAsState()

    Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                        onClick = onAddTask
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_task_button))
                }
            }
    ) { paddingValues ->
        Column(
                modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
        ) {
            Text(
                    text = stringResource(R.string.title_todo),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterButton(
                        text = stringResource(R.string.filter_current),
                        isSelected = selectedFilter == TaskFilter.CURRENT,
                        onClick = { taskViewModel.selectFilter(TaskFilter.CURRENT) }
                )
                FilterButton(
                        text = stringResource(R.string.filter_completed),
                        isSelected = selectedFilter == TaskFilter.COMPLETED,
                        onClick = { taskViewModel.selectFilter(TaskFilter.COMPLETED) }
                )
            }

            when (selectedFilter) {
                TaskFilter.CURRENT -> {
                    if (currentTasksList.isEmpty()) {
                        EmptyTasksMessage(message = stringResource(R.string.empty_tasks_current))
                    } else {
                        TaskList(
                                tasks = currentTasksList,
                                onTaskClick = onEditTask,
                                onTaskToggle = { task -> taskViewModel.toggleTaskCompletion(task) },
                                onDeleteTask = { task -> taskViewModel.deleteTask(task) }
                        )
                    }
                }
                TaskFilter.COMPLETED -> {
                    if (completedTasksList.isEmpty()) {
                        EmptyTasksMessage(message = stringResource(R.string.empty_tasks_completed))
                    } else {
                        TaskList(
                                tasks = completedTasksList,
                                onTaskClick = onEditTask,
                                onTaskToggle = { task -> taskViewModel.toggleTaskCompletion(task) },
                                onDeleteTask = { task -> taskViewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    TextButton(
        onClick = onClick,
        colors = ButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor
        )
    ) {
        Text(text = text)
    }
}

@Composable
fun TaskList(
    tasks: List<Task>,
    onTaskClick: (String) -> Unit,
    onTaskToggle: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit
) {
    LazyColumn {
        items(tasks) { task ->
            TaskItem(
                task = task,
                onTaskClick = { onTaskClick(task.id) },
                onTaskToggle = { onTaskToggle(task) },
                onDeleteTask = { onDeleteTask(task) }
            )
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onTaskClick: () -> Unit,
    onTaskToggle: () -> Unit,
    onDeleteTask: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onTaskToggle() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onTaskClick() }
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Bold,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                if (task.description.isNotEmpty()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyTasksMessage(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}