package com.example.taskpriorityapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.taskpriorityapp.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var repository: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"

        repository = TaskRepository(this)

        val savedKey = repository.getApiKey()
        if (savedKey.isNotEmpty()) {
            // Show masked key
            binding.etApiKey.setText(savedKey)
        }

        binding.btnSaveKey.setOnClickListener {
            val key = binding.etApiKey.text.toString().trim()
            if (key.isEmpty()) {
                binding.tilApiKey.error = "API key cannot be empty"
                return@setOnClickListener
            }
            if (!key.startsWith("sk-ant-")) {
                binding.tilApiKey.error = "Invalid key format (should start with sk-ant-)"
                return@setOnClickListener
            }
            binding.tilApiKey.error = null
            repository.saveApiKey(key)
            Toast.makeText(this, "API key saved successfully", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnClearKey.setOnClickListener {
            binding.etApiKey.setText("")
            repository.saveApiKey("")
            Toast.makeText(this, "API key cleared", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
