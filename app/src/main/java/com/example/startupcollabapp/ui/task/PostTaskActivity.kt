package com.example.startupcollabapp.ui.task

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.startupcollabapp.databinding.ActivityPostTaskBinding
import com.example.startupcollabapp.model.Task
import com.example.startupcollabapp.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PostTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostTaskBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnPostTask.setOnClickListener {
            postTask()
        }
    }

    private fun postTask() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val budget = binding.etBudget.text.toString().trim()

        if (title.isEmpty() || description.isEmpty() || budget.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnPostTask.isEnabled = false

        val userId = auth.uid ?: return
        
        // Fetch current user's name to store in Task (Denormalization for performance)
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val user = document.toObject(User::class.java)
                val userName = user?.username ?: "User"

                val taskId = db.collection("tasks").document().id
                val task = Task(
                    taskId = taskId,
                    title = title,
                    description = description,
                    budget = budget,
                    postedBy = userId,
                    postedByName = userName,
                    status = "OPEN",
                    timestamp = System.currentTimeMillis()
                )

                db.collection("tasks").document(taskId)
                    .set(task)
                    .addOnSuccessListener {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this, "Task Posted Successfully!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        binding.progressBar.visibility = View.GONE
                        binding.btnPostTask.isEnabled = true
                        Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.btnPostTask.isEnabled = true
                Toast.makeText(this, "Failed to fetch user profile", Toast.LENGTH_SHORT).show()
            }
    }
}
