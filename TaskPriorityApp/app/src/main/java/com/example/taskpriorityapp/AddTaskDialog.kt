package com.example.taskpriorityapp

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.taskpriorityapp.databinding.DialogAddTaskBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskDialog(
    private val existingTask: Task? = null,
    private val onSave: (Task) -> Unit
) : DialogFragment() {

    private lateinit var binding: DialogAddTaskBinding

    private val categories = arrayOf("General", "Work", "Personal", "Study", "Health", "Finance", "Other")
    private val priorities = arrayOf("High", "Medium", "Low")

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DialogAddTaskBinding.inflate(layoutInflater)

        setupCategorySpinner()
        setupPrioritySpinner()
        setupDatePicker()
        populateExistingTask()

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (existingTask == null) "Add Task" else "Edit Task")
            .setView(binding.root)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (validateAndSave()) {
                    dialog.dismiss()
                }
            }
        }

        return dialog
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupPrioritySpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, priorities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = adapter
        binding.spinnerPriority.setSelection(1) // Default: Medium
    }

    private fun setupDatePicker() {
        binding.etDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    val date = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year)
                    binding.etDeadline.setText(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun populateExistingTask() {
        existingTask?.let { task ->
            binding.etTitle.setText(task.title)
            binding.etDescription.setText(task.description)
            binding.etDeadline.setText(task.deadline)
            binding.etHours.setText(task.estimatedHours.toString())
            val catIndex = categories.indexOf(task.category).coerceAtLeast(0)
            binding.spinnerCategory.setSelection(catIndex)
            val priIndex = priorities.indexOf(task.priority).coerceAtLeast(1)
            binding.spinnerPriority.setSelection(priIndex)
        }
    }

    private fun validateAndSave(): Boolean {
        val title = binding.etTitle.text.toString().trim()
        if (title.isEmpty()) {
            binding.tilTitle.error = "Title is required"
            return false
        }
        binding.tilTitle.error = null

        val hours = binding.etHours.text.toString().toIntOrNull() ?: 1
        if (hours < 1) {
            binding.tilHours.error = "Must be at least 1 hour"
            return false
        }
        binding.tilHours.error = null

        val task = Task(
            id = existingTask?.id ?: System.currentTimeMillis(),
            title = title,
            description = binding.etDescription.text.toString().trim(),
            deadline = binding.etDeadline.text.toString().trim(),
            estimatedHours = hours,
            category = categories[binding.spinnerCategory.selectedItemPosition],
            priority = priorities[binding.spinnerPriority.selectedItemPosition]
        )
        onSave(task)
        return true
    }
}
