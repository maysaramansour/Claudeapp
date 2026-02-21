package com.example.taskpriorityapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.taskpriorityapp.databinding.ItemTaskBinding

class TaskAdapter(
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.tvTitle.text = task.title
            binding.tvCategory.text = task.category
            binding.tvHours.text = "${task.estimatedHours}h"

            if (task.description.isNotEmpty()) {
                binding.tvDescription.text = task.description
                binding.tvDescription.visibility = android.view.View.VISIBLE
            } else {
                binding.tvDescription.visibility = android.view.View.GONE
            }

            if (task.deadline.isNotEmpty()) {
                binding.tvDeadline.text = "Due: ${task.deadline}"
                binding.tvDeadline.visibility = android.view.View.VISIBLE
            } else {
                binding.tvDeadline.visibility = android.view.View.GONE
            }

            val priorityColor = when (task.priority) {
                "High" -> ContextCompat.getColor(binding.root.context, R.color.priority_high)
                "Low" -> ContextCompat.getColor(binding.root.context, R.color.priority_low)
                else -> ContextCompat.getColor(binding.root.context, R.color.priority_medium)
            }
            binding.viewPriorityIndicator.setBackgroundColor(priorityColor)
            binding.tvPriority.text = task.priority
            binding.tvPriority.setTextColor(priorityColor)

            binding.btnEdit.setOnClickListener { onEdit(task) }
            binding.btnDelete.setOnClickListener { onDelete(task) }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem == newItem
    }
}
