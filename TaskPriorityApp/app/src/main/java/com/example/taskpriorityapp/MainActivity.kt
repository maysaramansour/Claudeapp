package com.example.taskpriorityapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskpriorityapp.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var repository: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        repository = TaskRepository(this)

        taskAdapter = TaskAdapter(
            onEdit = { task -> showAddTaskDialog(task) },
            onDelete = { task -> confirmDeleteTask(task) }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }

        loadTasks()

        binding.fabAddTask.setOnClickListener {
            showAddTaskDialog(null)
        }

        binding.btnGeneratePlan.setOnClickListener {
            generatePlan()
        }
    }

    override fun onResume() {
        super.onResume()
        // Reload tasks in case they were modified
        loadTasks()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_clear_tasks -> {
                confirmClearTasks()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadTasks() {
        val tasks = repository.loadTasks()
        taskAdapter.submitList(tasks.toMutableList())
        updateEmptyState(tasks.isEmpty())
    }

    private fun showAddTaskDialog(existingTask: Task?) {
        val dialog = AddTaskDialog(existingTask) { savedTask ->
            val currentTasks = taskAdapter.currentList.toMutableList()
            if (existingTask == null) {
                currentTasks.add(savedTask)
            } else {
                val index = currentTasks.indexOfFirst { it.id == savedTask.id }
                if (index >= 0) currentTasks[index] = savedTask
            }
            taskAdapter.submitList(currentTasks)
            repository.saveTasks(currentTasks)
            updateEmptyState(currentTasks.isEmpty())
        }
        dialog.show(supportFragmentManager, "AddTaskDialog")
    }

    private fun confirmDeleteTask(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete '${task.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                val tasks = taskAdapter.currentList.toMutableList()
                tasks.removeAll { it.id == task.id }
                taskAdapter.submitList(tasks)
                repository.saveTasks(tasks)
                updateEmptyState(tasks.isEmpty())
                Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmClearTasks() {
        if (taskAdapter.currentList.isEmpty()) {
            Toast.makeText(this, "No tasks to clear", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Clear All Tasks")
            .setMessage("This will delete all ${taskAdapter.currentList.size} tasks. Continue?")
            .setPositiveButton("Clear All") { _, _ ->
                taskAdapter.submitList(emptyList())
                repository.saveTasks(emptyList())
                updateEmptyState(true)
                Toast.makeText(this, "All tasks cleared", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun generatePlan() {
        val tasks = taskAdapter.currentList
        if (tasks.isEmpty()) {
            Toast.makeText(this, "Add some tasks first!", Toast.LENGTH_SHORT).show()
            return
        }

        val apiKey = repository.getApiKey()
        if (apiKey.isEmpty()) {
            Toast.makeText(
                this,
                "Please set your Claude API key in Settings first",
                Toast.LENGTH_LONG
            ).show()
            startActivity(Intent(this, SettingsActivity::class.java))
            return
        }

        binding.btnGeneratePlan.isEnabled = false
        binding.fabAddTask.isEnabled = false
        binding.progressLayout.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val service = ClaudeApiService(apiKey)
                val result = withContext(Dispatchers.IO) {
                    service.getPrioritizedPlan(tasks)
                }

                result.onSuccess { plan ->
                    val intent = Intent(this@MainActivity, PlanActivity::class.java).apply {
                        putExtra(PlanActivity.EXTRA_PLAN, plan)
                        putExtra(PlanActivity.EXTRA_TASK_COUNT, tasks.size)
                    }
                    startActivity(intent)
                }.onFailure { error ->
                    val message = when {
                        error.message?.contains("401") == true -> "Invalid API key. Please check your settings."
                        error.message?.contains("429") == true -> "Rate limit exceeded. Please wait and try again."
                        else -> "Error: ${error.message}"
                    }
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Could not generate plan")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .show()
                }
            } finally {
                binding.btnGeneratePlan.isEnabled = true
                binding.fabAddTask.isEnabled = true
                binding.progressLayout.visibility = View.GONE
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyStateLayout.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.btnGeneratePlan.isEnabled = !isEmpty
    }
}
