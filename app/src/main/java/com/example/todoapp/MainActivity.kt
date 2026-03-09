package com.example.todoapp

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.adapter.TaskAdapter
import com.example.todoapp.model.Task
import com.example.todoapp.model.TaskDatabase
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAddTask: FloatingActionButton
    private lateinit var adapter: TaskAdapter
    private lateinit var database: TaskDatabase
    private lateinit var tvEmpty: TextView
    private lateinit var taskCounter: TextView
    private var taskList = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        fabAddTask = findViewById(R.id.fabAddTask)
        tvEmpty = findViewById(R.id.tvEmpty)
        taskCounter = findViewById(R.id.taskCounter)

        database = TaskDatabase.getDatabase(this)

        adapter = TaskAdapter(
            taskList = taskList,
            onTaskChanged = {
                updateAllTasks()
            },
            onTaskEdit = { position ->
                showEditDialog(position)
            },
            onTaskDelete = { position ->
                deleteTaskFromDatabase(position)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadTasks()

        fabAddTask.setOnClickListener {
            showAddDialog()
        }

        setupSwipeToDelete()
    }

    private fun loadTasks() {
        lifecycleScope.launch {
            val tasksFromDb = database.taskDao().getAllTasks()
            taskList.clear()
            taskList.addAll(tasksFromDb)
            adapter.notifyDataSetChanged()
            taskCounter.text = "You have ${taskList.size} tasks today"
            updateEmptyState()
        }
    }

    private fun showAddDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)
        val editText = dialogView.findViewById<EditText>(R.id.etTask)

        AlertDialog.Builder(this)
            .setTitle("Add New Task")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val taskTitle = editText.text.toString().trim()

                if (taskTitle.isNotEmpty()) {
                    val newTask = Task(title = taskTitle)
                    lifecycleScope.launch {
                        database.taskDao().insertTask(newTask)
                        loadTasks()
                    }
                } else {
                    Toast.makeText(this, "Task cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditDialog(position: Int) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)
        val editText = dialogView.findViewById<EditText>(R.id.etTask)
        editText.setText(taskList[position].title)

        AlertDialog.Builder(this)
            .setTitle("Edit Task")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val updatedTitle = editText.text.toString().trim()

                if (updatedTitle.isNotEmpty()) {
                    taskList[position].title = updatedTitle
                    lifecycleScope.launch {
                        database.taskDao().updateTask(taskList[position])
                        loadTasks()
                    }
                } else {
                    Toast.makeText(this, "Task cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    private fun deleteTaskFromDatabase(position: Int) {
        if (position != RecyclerView.NO_POSITION) {
            lifecycleScope.launch {
                database.taskDao().deleteTask(taskList[position])
                loadTasks()
                Toast.makeText(this@MainActivity, "Task deleted", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    lifecycleScope.launch {
                        database.taskDao().deleteTask(taskList[position])
                        loadTasks()
                        Toast.makeText(this@MainActivity, "Task deleted", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(recyclerView)
    }

    private fun updateAllTasks() {
        lifecycleScope.launch {
            taskList.forEach { task ->
                database.taskDao().updateTask(task)
            }
            taskCounter.text = "You have ${taskList.size} tasks today"
            updateEmptyState()
        }
    }

    private fun updateEmptyState() {
        if (taskList.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
}