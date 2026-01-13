package com.example.todo.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.todo.TodoApplication
import com.example.todo.model.Task

@Database(
        entities = [TaskEntity::class],
        version = 1,
        exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: TaskDatabase? = null

        fun getDatabase(): TaskDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                        TodoApplication.context,
                        TaskDatabase::class.java,
                        "task_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}