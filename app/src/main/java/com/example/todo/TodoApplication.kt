package com.example.todo

import android.app.Application
import android.content.Context

class TodoApplication : Application() {
    companion object {
        lateinit var context: Context
            private set
    }

    override fun onCreate() {
        super.onCreate()
        context = applicationContext
    }
}