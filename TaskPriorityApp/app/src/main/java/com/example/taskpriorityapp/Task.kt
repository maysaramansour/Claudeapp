package com.example.taskpriorityapp

import java.io.Serializable

data class Task(
    val id: Long = System.currentTimeMillis(),
    var title: String,
    var description: String = "",
    var deadline: String = "",
    var estimatedHours: Int = 1,
    var category: String = "General",
    var priority: String = "Medium"
) : Serializable
