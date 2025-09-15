package com.example.unihub

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.unihub.utils.CsvCreditsStore
import java.text.DecimalFormat

class CreditsActivity : AppCompatActivity() {
    
    // Using existing layout elements
    private lateinit var backButton: ImageView
    
    private var studentId: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_credits)
        
        // Get student ID from intent
        studentId = intent.getStringExtra("USER_ID") ?: "default_student"
        
        initializeViews()
        setupClickListeners()
        loadCreditsData()
    }
    
    private fun initializeViews() {
        try {
            backButton = findViewById(R.id.backButton)
            
            Log.d("CreditsActivity", "Views initialized successfully")
        } catch (e: Exception) {
            Log.e("CreditsActivity", "Error initializing views: ${e.message}")
        }
    }
    
    private fun setupClickListeners() {
        backButton.setOnClickListener {
            finish()
        }
    }
    
    private fun loadCreditsData() {
        try {
            val summary = CsvCreditsStore.getCreditSummary(this, studentId)
            val records = CsvCreditsStore.getStudentCredits(this, studentId)
            
            Log.d("CreditsActivity", "Credits data loaded: $summary")
            Toast.makeText(this, "Credits loaded: ${summary.totalCreditsEarned} credits, GPA: ${DecimalFormat("#.##").format(summary.gpa)}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e("CreditsActivity", "Error loading credits data: ${e.message}")
            Toast.makeText(this, "Error loading credits data", Toast.LENGTH_SHORT).show()
        }
    }
}


