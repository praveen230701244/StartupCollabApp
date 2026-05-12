package com.example.startupcollabapp.ui.chat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.startupcollabapp.adapter.ChatAdapter
import com.example.startupcollabapp.databinding.ActivityChatBinding
import com.example.startupcollabapp.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var adapter: ChatAdapter
    private lateinit var taskId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        taskId = intent.getStringExtra("taskId") ?: ""
        val taskTitle = intent.getStringExtra("taskTitle") ?: "Chat"

        if (taskId.isEmpty()) {
            finish()
            return
        }

        binding.tvChatPartner.text = "Project Chat"
        binding.tvTaskTitle.text = taskTitle
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        loadMessages()
        setupListeners()
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter()
        binding.rvChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.rvChat.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            sendMessage(text)
        }
    }

    private fun loadMessages() {
        db.collection("tasks").document(taskId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener

                val messages = value?.toObjects(Message::class.java) ?: emptyList()
                adapter.submitList(messages) {
                    if (messages.isNotEmpty()) {
                        binding.rvChat.smoothScrollToPosition(messages.size - 1)
                    }
                }
            }
    }

    private fun sendMessage(text: String) {
        val currentUserId = auth.uid ?: return
        
        val message = Message(
            senderId = currentUserId,
            text = text,
            timestamp = System.currentTimeMillis()
        )

        binding.etMessage.setText("")

        db.collection("tasks").document(taskId)
            .collection("messages")
            .add(message)
    }
}
