package com.example.todo.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todo.model.Task
import com.example.todo.viewmodel.TaskViewModel
import java.util.*
import androidx.compose.ui.res.stringResource
import com.example.todo.R

@Composable
fun EditTaskScreen(
    taskId: String = "",
    onBack: () -> Unit,
    taskViewModel: TaskViewModel = viewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val isEditing = taskId.isNotEmpty()

    LaunchedEffect(taskId) {
        if (isEditing) {
            taskViewModel.getTaskById(taskId)?.let { task ->
                title = task.title
                description = task.description
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Верхняя панель с кнопками
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back_button))
            }

            if (isEditing) {
                IconButton(
                    onClick = {
                        taskViewModel.deleteTask(Task(id = taskId, title = "", description = ""))
                        onBack()
                    }
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete_button),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isEditing)
                stringResource(R.string.edit_task_title_edit)
            else
                stringResource(R.string.edit_task_title_new),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Поле названия
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(stringResource(R.string.task_title_hint)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(stringResource(R.string.task_description_hint)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            maxLines = 10
        )

        Spacer(modifier = Modifier.weight(1f))

        // Кнопка сохранения
        Button(
            onClick = {
                val trimmedTitle = title.trim()
                if (trimmedTitle.isEmpty()) return@Button

                val currentTask = if (isEditing) {
                    taskViewModel.getTaskById(taskId)
                }  else null

                val task = Task(
                    id = if (isEditing) taskId else UUID.randomUUID().toString(),
                    title = trimmedTitle,
                    description = description.trim(),
                    isCompleted = currentTask?.isCompleted ?: false
                )

                if (isEditing) {
                    taskViewModel.updateTask(task)
                } else {
                    taskViewModel.addTask(task)
                }

                onBack()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = title.trim().isNotEmpty()
        ) {
            Text(
                text = if (isEditing)
                    stringResource(R.string.save_button)
                else
                    stringResource(R.string.add_button)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}