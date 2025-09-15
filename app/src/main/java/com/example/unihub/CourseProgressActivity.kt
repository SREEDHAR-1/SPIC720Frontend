package com.example.unihub

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.unihub.utils.CsvCreditsStore
import java.text.DecimalFormat

class CourseProgressActivity : AppCompatActivity() {
    
    // Using existing layout elements
    private lateinit var backButton: ImageView
    
    private var studentId: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_courseprogress)
        
        // Get student ID from intent
        studentId = intent.getStringExtra("USER_ID") ?: "default_student"
        
        initializeViews()
        setupClickListeners()
        loadProgressData()
    }
    
    private fun initializeViews() {
        try {
            backButton = findViewById(R.id.back_button)
            
            Log.d("CourseProgressActivity", "Views initialized successfully")
        } catch (e: Exception) {
            Log.e("CourseProgressActivity", "Error initializing views: ${e.message}")
        }
    }
    
    private fun setupClickListeners() {
        backButton.setOnClickListener {
            finish()
        }
    }
    
    private fun loadProgressData() {
        try {
            val summary = CsvCreditsStore.getCreditSummary(this, studentId)
            val records = CsvCreditsStore.getStudentCredits(this, studentId)
            
            // Calculate semester GPA (latest semester)
            val latestSemester = records.maxByOrNull { it.semester }?.semester ?: ""
            val semesterRecords = CsvCreditsStore.getCreditsBySemester(this, studentId, latestSemester)
            val semesterGPA = calculateSemesterGPA(semesterRecords)
            
            // Update UI elements with actual data
            findViewById<TextView>(R.id.courses_completed)?.text = summary.completedCourses.toString()
            findViewById<TextView>(R.id.gpa)?.text = DecimalFormat("#.#").format(summary.gpa)
            
            Log.d("CourseProgressActivity", "Progress data loaded: CGPA=${summary.gpa}, Credits=${summary.totalCreditsEarned}")
            Toast.makeText(this, "CGPA: ${DecimalFormat("#.##").format(summary.gpa)}, Credits: ${summary.totalCreditsEarned}, Semester GPA: ${DecimalFormat("#.##").format(semesterGPA)}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e("CourseProgressActivity", "Error loading progress data: ${e.message}")
            Toast.makeText(this, "Error loading progress data", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun calculateSemesterGPA(records: List<com.example.unihub.utils.CreditRecord>): Double {
        if (records.isEmpty()) return 0.0
        
        val gradePoints = records.sumOf { record ->
            val gradePoint = when (record.grade) {
                "A", "A+" -> 4.0
                "A-" -> 3.7
                "B+" -> 3.3
                "B" -> 3.0
                "B-" -> 2.7
                "C+" -> 2.3
                "C" -> 2.0
                "C-" -> 1.7
                "D+" -> 1.3
                "D" -> 1.0
                "F" -> 0.0
                else -> 0.0
            }
            gradePoint * record.creditsEarned
        }
        
        val totalCredits = records.sumOf { it.creditsEarned }
        return if (totalCredits > 0) gradePoints / totalCredits else 0.0
    }
    
}


