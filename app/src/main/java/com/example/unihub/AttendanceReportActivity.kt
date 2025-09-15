package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.unihub.utils.CsvAttendanceStore
import java.text.SimpleDateFormat
import java.util.*

class AttendanceReportActivity : AppCompatActivity() {

    // UI Components
    private lateinit var ivBackArrow: ImageView
    private lateinit var btnDay: Button
    private lateinit var btnWeek: Button
    private lateinit var btnMonth: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendancereport)

        initializeViews()
        setupClickListeners()
        loadTodayAttendance()
    }

    private fun initializeViews() {
        try {
            ivBackArrow = findViewById(R.id.iv_back_arrow)
            btnDay = findViewById(R.id.btnDay)
            btnWeek = findViewById(R.id.btnWeek)
            btnMonth = findViewById(R.id.btnMonth)
            
            Log.d("AttendanceReport", "All views initialized successfully")
        } catch (e: Exception) {
            Log.e("AttendanceReport", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupClickListeners() {
        try {
            // Back arrow click listener
            ivBackArrow.setOnClickListener {
                Log.d("AttendanceReport", "Back button clicked")
                finish() // Go back to previous activity
            }

            btnDay.setOnClickListener {
                Log.d("AttendanceReport", "Day button clicked")
                updateButtonStyles(btnDay, btnWeek, btnMonth)
                // Day view functionality removed - AttendanceDayActivity deleted
                Toast.makeText(this, "Day view not available", Toast.LENGTH_SHORT).show()
            }

            btnWeek.setOnClickListener {
                Log.d("AttendanceReport", "Week button clicked")
                updateButtonStyles(btnWeek, btnDay, btnMonth)
                val intent = Intent(this, AttendanceWeeklyActivity::class.java)
                passUserData(intent)
                startActivity(intent)
                Toast.makeText(this, "Opening Week View", Toast.LENGTH_SHORT).show()
            }

            btnMonth.setOnClickListener {
                Log.d("AttendanceReport", "Month button clicked")
                updateButtonStyles(btnMonth, btnDay, btnWeek)
                val intent = Intent(this, AttendanceMonthlyActivity::class.java)
                passUserData(intent)
                startActivity(intent)
                Toast.makeText(this, "Opening Month View", Toast.LENGTH_SHORT).show()
            }

            Log.d("AttendanceReport", "All click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("AttendanceReport", "Error setting up click listeners: ${e.message}")
            Toast.makeText(this, "Error setting up click listeners", Toast.LENGTH_SHORT).show()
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
            
            Log.d("AttendanceReport", "Button styles updated successfully")
        } catch (e: Exception) {
            Log.e("AttendanceReport", "Error updating button styles: ${e.message}")
        }
    }

    private fun loadTodayAttendance() {
        try {
            val studentId = intent.getStringExtra("USER_ID") ?: "default_student"
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            
            // Get today's attendance records
            val todayAttendance = CsvAttendanceStore.getAttendanceByDate(this, studentId, today)
            
            if (todayAttendance.isEmpty()) {
                Toast.makeText(this, "No attendance records for today", Toast.LENGTH_SHORT).show()
            } else {
                val summary = "Today's Attendance:\n" +
                        todayAttendance.joinToString("\n") { record ->
                            "• ${record.courseId} - ${record.status}"
                        }
                Toast.makeText(this, summary, Toast.LENGTH_LONG).show()
            }
            
            Log.d("AttendanceReport", "Loaded ${todayAttendance.size} attendance records for today")
        } catch (e: Exception) {
            Log.e("AttendanceReport", "Error loading today's attendance: ${e.message}")
            Toast.makeText(this, "Error loading attendance data", Toast.LENGTH_SHORT).show()
        }
    }

    private fun passUserData(intent: Intent) {
        // Pass user data to the next activity
        intent.putExtra("USER_ID", getIntent().getStringExtra("USER_ID"))
        intent.putExtra("FULL_NAME", getIntent().getStringExtra("FULL_NAME"))
        intent.putExtra("REGISTER_NUMBER", getIntent().getStringExtra("REGISTER_NUMBER"))
        intent.putExtra("DEPARTMENT", getIntent().getStringExtra("DEPARTMENT"))
        intent.putExtra("COLLEGE_NAME", getIntent().getStringExtra("COLLEGE_NAME"))
        intent.putExtra("PROGRAM", getIntent().getStringExtra("PROGRAM"))
        intent.putExtra("JOIN_YEAR", getIntent().getStringExtra("JOIN_YEAR"))
        intent.putExtra("ADMISSION_DATE", getIntent().getStringExtra("ADMISSION_DATE"))
        intent.putExtra("PHONE", getIntent().getStringExtra("PHONE"))
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}