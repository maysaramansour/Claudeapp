package com.example.taskpriorityapp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.taskpriorityapp.databinding.ActivityPlanBinding

class PlanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlanBinding

    companion object {
        const val EXTRA_PLAN = "extra_plan"
        const val EXTRA_TASK_COUNT = "extra_task_count"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Work Plan"

        val plan = intent.getStringExtra(EXTRA_PLAN) ?: "No plan generated."
        val taskCount = intent.getIntExtra(EXTRA_TASK_COUNT, 0)

        binding.tvTaskCount.text = "Plan for $taskCount task${if (taskCount != 1) "s" else ""}"
        binding.tvPlanContent.text = plan

        binding.btnCopy.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Work Plan", plan))
            Toast.makeText(this, "Plan copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        binding.btnShare.setOnClickListener {
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, plan)
                putExtra(android.content.Intent.EXTRA_SUBJECT, "My Prioritized Work Plan")
            }
            startActivity(android.content.Intent.createChooser(intent, "Share plan via"))
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
