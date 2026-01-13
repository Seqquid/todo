package com.example.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todo.ui.theme.TodoTheme
import com.example.todo.screens.TaskListScreen
import com.example.todo.screens.EditTaskScreen
import com.example.todo.viewmodel.TaskViewModel
import com.example.todo.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodoTheme {
                TodoApp()
            }
        }
    }
}

@Composable
fun TodoApp() {
    val navController = rememberNavController()
    val factory = TaskViewModelFactory()
    val taskViewModel: TaskViewModel = viewModel(factory = factory)

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
                navController = navController,
                startDestination = "task_list",
                modifier = Modifier.padding(innerPadding)
        ) {
            composable("task_list") {
                TaskListScreen(
                        taskViewModel = taskViewModel,
                        onAddTask = { navController.navigate("edit_task") },
                        onEditTask = { taskId -> navController.navigate("edit_task/$taskId") }
                )
            }
            composable("edit_task") {
                EditTaskScreen(
                        taskViewModel = taskViewModel,
                        onBack = { navController.popBackStack() }
                )
            }
            composable("edit_task/{taskId}") { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
                EditTaskScreen(
                        taskId = taskId,
                        taskViewModel = taskViewModel,
                        onBack = { navController.popBackStack() }
                )
            }
        }
    }
}