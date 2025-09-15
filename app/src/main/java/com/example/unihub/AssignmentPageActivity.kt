package com.example.unihub

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.unihub.utils.CsvAssignmentStore

class AssignmentPageActivity : AppCompatActivity() {
    
    private lateinit var btnAll: Button
    private lateinit var btnPending: Button
    private lateinit var btnGraded: Button
    private lateinit var backArrow: ImageView
    // Using existing layout elements
    
    private var studentId: String = ""
    private var allAssignments: List<com.example.unihub.utils.Assignment> = emptyList()
    private var currentFilter: String = "ALL" // ALL, PENDING, GRADED
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assignmentpage)
        
        // Get student ID from intent
        studentId = intent.getStringExtra("USER_ID") ?: "default_student"
        
        initializeViews()
        setupClickListeners()
        loadAssignments()
    }
    
    private fun initializeViews() {
        try {
            // Initialize filter buttons
            btnAll = findViewById(R.id.btnAll)
            btnPending = findViewById(R.id.btnPending)
            btnGraded = findViewById(R.id.btnGraded)
            backArrow = findViewById(R.id.iv_back_arrow)
            // Using existing layout elements
            
            Log.d("AssignmentPage", "All views initialized successfully")
        } catch (e: Exception) {
            Log.e("AssignmentPage", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupClickListeners() {
        try {
            // Back arrow click listener
            backArrow.setOnClickListener {
                Log.d("AssignmentPage", "Back arrow clicked")
                finish() // Go back to previous activity
            }
            
            btnAll.setOnClickListener {
                Log.d("AssignmentPage", "All button clicked")
                currentFilter = "ALL"
                updateButtonStyles(btnAll, btnPending, btnGraded)
                displayAssignments()
            }
            
            btnPending.setOnClickListener {
                Log.d("AssignmentPage", "Pending button clicked")
                currentFilter = "PENDING"
                updateButtonStyles(btnPending, btnAll, btnGraded)
                displayAssignments()
            }
            
            btnGraded.setOnClickListener {
                Log.d("AssignmentPage", "Graded button clicked")
                currentFilter = "GRADED"
                updateButtonStyles(btnGraded, btnAll, btnPending)
                displayAssignments()
            }
            
            Log.d("AssignmentPage", "All click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("AssignmentPage", "Error setting up click listeners: ${e.message}")
            Toast.makeText(this, "Error setting up click listeners", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadAssignments() {
        try {
            allAssignments = CsvAssignmentStore.getStudentAssignments(this, studentId)
            val summary = CsvAssignmentStore.getAssignmentSummary(this, studentId)
            Log.d("AssignmentPage", "Loaded ${allAssignments.size} assignments")
            
            // Display assignments with current filter
            displayAssignments()
            
            Toast.makeText(this, "Assignments: ${summary["total"]} total, ${summary["pending"]} pending, ${summary["graded"]} graded", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e("AssignmentPage", "Error loading assignments: ${e.message}")
            Toast.makeText(this, "Error loading assignments", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun displayAssignments() {
        try {
            // Get filtered assignments based on current filter
            val filteredAssignments = when (currentFilter) {
                "PENDING" -> allAssignments.filter { it.status == "PENDING" }
                "GRADED" -> allAssignments.filter { it.status == "GRADED" }
                else -> allAssignments
            }
            
            Log.d("AssignmentPage", "Displaying ${filteredAssignments.size} assignments with filter: $currentFilter")
            
            // Show filtered assignments in a simple way
            val message = when (currentFilter) {
                "PENDING" -> {
                    if (filteredAssignments.isEmpty()) {
                        "No pending assignments found"
                    } else {
                        "Pending Assignments:\n" + filteredAssignments.joinToString("\n") { 
                            "• ${it.assignmentTitle} (${it.courseCode}) - Due: ${it.dueDate}"
                        }
                    }
                }
                "GRADED" -> {
                    if (filteredAssignments.isEmpty()) {
                        "No graded assignments found"
                    } else {
                        "Graded Assignments:\n" + filteredAssignments.joinToString("\n") { 
                            "• ${it.assignmentTitle} (${it.courseCode}) - Grade: ${it.grade ?: "N/A"}"
                        }
                    }
                }
                else -> {
                    if (filteredAssignments.isEmpty()) {
                        "No assignments found"
                    } else {
                        "All Assignments:\n" + filteredAssignments.joinToString("\n") { 
                            "• ${it.assignmentTitle} (${it.courseCode}) - Status: ${it.status}"
                        }
                    }
                }
            }
            
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            
        } catch (e: Exception) {
            Log.e("AssignmentPage", "Error displaying assignments: ${e.message}")
            Toast.makeText(this, "Error displaying assignments", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun updateButtonStyles(selectedButton: Button, unselectedButton1: Button, unselectedButton2: Button) {
        try {
            // Set selected button style
            selectedButton.setBackgroundResource(R.drawable.button_purple_selected)
            selectedButton.setTextColor(resources.getColor(android.R.color.white, null))
            
            // Set unselected button styles
            unselectedButton1.setBackgroundResource(R.drawable.button_gray_unselected)
            unselectedButton1.setTextColor(resources.getColor(android.R.color.black, null))
            
            unselectedButton2.setBackgroundResource(R.drawable.button_gray_unselected)
            unselectedButton2.setTextColor(resources.getColor(android.R.color.black, null))
            
            Log.d("AssignmentPage", "Button styles updated successfully")
        } catch (e: Exception) {
            Log.e("AssignmentPage", "Error updating button styles: ${e.message}")
        }
    }
}


