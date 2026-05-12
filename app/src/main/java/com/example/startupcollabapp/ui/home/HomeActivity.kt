package com.example.startupcollabapp.ui.home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.startupcollabapp.adapter.TaskAdapter
import com.example.startupcollabapp.databinding.ActivityHomeBinding
import com.example.startupcollabapp.model.Task
import com.example.startupcollabapp.ui.auth.LoginActivity
import com.example.startupcollabapp.ui.task.PostTaskActivity
import com.example.startupcollabapp.ui.task.TaskDetailActivity
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var adapter: TaskAdapter
    private var allTasks = listOf<Task>()
    private var currentTab = 0 // 0: Explore, 1: My Tasks

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        loadTasks()
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter { task ->
            val intent = Intent(this, TaskDetailActivity::class.java)
            intent.putExtra("taskId", task.taskId)
            startActivity(intent)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        binding.addTaskBtn.setOnClickListener {
            startActivity(Intent(this, PostTaskActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                filterAndDisplay()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterAndDisplay()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadTasks() {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("tasks")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                binding.progressBar.visibility = View.GONE
                if (error != null) {
                    Toast.makeText(this, "Error loading tasks", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                allTasks = value?.toObjects(Task::class.java) ?: emptyList()
                filterAndDisplay()
            }
    }

    private fun filterAndDisplay() {
        val query = binding.etSearch.text.toString().lowercase()
        val userId = auth.uid

        val filteredList = allTasks.filter { task ->
            val matchesSearch = task.title.lowercase().contains(query) || 
                                task.description.lowercase().contains(query)
            
            val matchesTab = if (currentTab == 0) {
                task.status == "OPEN" && task.postedBy != userId
            } else {
                task.postedBy == userId || task.acceptedBy == userId
            }

            matchesSearch && matchesTab
        }

        adapter.submitList(filteredList)
        binding.tvEmpty.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
    }
}
