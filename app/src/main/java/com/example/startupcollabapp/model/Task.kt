package com.example.startupcollabapp.model

data class Task(
    val taskId: String = "",
    val title: String = "",
    val description: String = "",
    val budget: String = "",
    val status: String = "OPEN", // OPEN, ACCEPTED, COMPLETED
    val postedBy: String = "",
    val postedByName: String = "",
    val acceptedBy: String = "",
    val acceptedByName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
