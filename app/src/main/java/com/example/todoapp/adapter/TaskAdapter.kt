package com.example.todoapp.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.R
import com.example.todoapp.model.Task

class TaskAdapter(
    private val taskList: MutableList<Task>,
    private val onTaskChanged: () -> Unit,
    private val onTaskEdit: (Int) -> Unit,
    private val onTaskDelete: (Int) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxTask)
        val taskTitle: TextView = itemView.findViewById(R.id.textTaskTitle)
        val deleteBtn: ImageView = itemView.findViewById(R.id.imageDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.task_item, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]

        holder.taskTitle.text = task.title

        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = task.isCompleted

        if (task.isCompleted) {
            holder.taskTitle.paintFlags =
                holder.taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.taskTitle.alpha = 0.55f
        } else {
            holder.taskTitle.paintFlags =
                holder.taskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.taskTitle.alpha = 1.0f
        }

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            task.isCompleted = isChecked

            if (isChecked) {
                holder.taskTitle.paintFlags =
                    holder.taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                holder.taskTitle.alpha = 0.55f
            } else {
                holder.taskTitle.paintFlags =
                    holder.taskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                holder.taskTitle.alpha = 1.0f
            }

            onTaskChanged()
        }

        holder.deleteBtn.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onTaskDelete(pos)
            }
        }

        holder.itemView.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onTaskEdit(pos)
            }
        }
    }

    override fun getItemCount(): Int = taskList.size
}