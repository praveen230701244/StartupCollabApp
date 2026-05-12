package com.example.startupcollabapp.ui.task

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.startupcollabapp.R
import com.example.startupcollabapp.databinding.ActivityTaskDetailBinding
import com.example.startupcollabapp.model.Task
import com.example.startupcollabapp.model.User
import com.example.startupcollabapp.ui.chat.ChatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var taskId: String
    private var currentTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        taskId = intent.getStringExtra("taskId") ?: ""
        if (taskId.isEmpty()) {
            finish()
            return
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
        
        loadTaskDetails()
        setupListeners()
    }

    private fun loadTaskDetails() {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("tasks").document(taskId)
            .addSnapshotListener { snapshot, error ->
                binding.progressBar.visibility = View.GONE
                if (error != null || snapshot == null) return@addSnapshotListener

                val task = snapshot.toObject(Task::class.java)
                if (task != null) {
                    currentTask = task
                    updateUI(task)
                }
            }
    }

    private fun updateUI(task: Task) {
        binding.tvTitle.text = task.title
        binding.tvDescription.text = task.description
        binding.tvBudget.text = "₹${task.budget}"
        binding.tvPostedBy.text = "Posted by @${task.postedByName}"
        binding.chipStatus.text = task.status

        val currentUserId = auth.uid

        // UI state based on status and ownership
        when (task.status) {
            "OPEN" -> {
                binding.chipStatus.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.chat_bg_in))
                binding.btnAccept.visibility = if (task.postedBy == currentUserId) View.GONE else View.VISIBLE
                binding.btnChat.visibility = if (task.postedBy == currentUserId) View.GONE else View.VISIBLE
            }
            "ACCEPTED" -> {
                binding.chipStatus.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.brand_primary))
                binding.chipStatus.setTextColor(ContextCompat.getColor(this, R.color.white))
                binding.btnAccept.text = "Accepted"
                binding.btnAccept.isEnabled = false
                
                // Show chat if you are the poster or the one who accepted
                binding.btnChat.visibility = if (task.postedBy == currentUserId || task.acceptedBy == currentUserId) View.VISIBLE else View.GONE
            }
        }
    }

    private fun setupListeners() {
        binding.btnAccept.setOnClickListener {
            acceptTask()
        }

        binding.btnChat.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("taskId", taskId)
            intent.putExtra("taskTitle", currentTask?.title)
            startActivity(intent)
        }
    }

    private fun acceptTask() {
        val userId = auth.uid ?: return
        
        binding.progressBar.visibility = View.VISIBLE
        
        // Fetch current user's name
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val user = document.toObject(User::class.java)
                val userName = user?.username ?: "User"

                db.collection("tasks").document(taskId)
                    .update(mapOf(
                        "status" to "ACCEPTED",
                        "acceptedBy" to userId,
                        "acceptedByName" to userName
                    ))
                    .addOnSuccessListener {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this, "Task Accepted! You can now chat.", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
    }
}
