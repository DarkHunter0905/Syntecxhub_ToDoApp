package com.example.todoapp.utils

import android.content.Context
import com.example.todoapp.model.Task
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PrefManager(context: Context) {

    private val sharedPreferences =
        context.getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)

    private val gson = Gson()

    fun saveTasks(taskList: MutableList<Task>) {
        val json = gson.toJson(taskList)
        sharedPreferences.edit().putString("task_list", json).apply()
    }

    fun loadTasks(): MutableList<Task> {
        val json = sharedPreferences.getString("task_list", null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<Task>>() {}.type
            gson.fromJson(json, type)
        } else {
            mutableListOf()
        }
    }
}