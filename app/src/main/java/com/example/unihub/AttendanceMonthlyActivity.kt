package com.example.unihub

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.example.unihub.utils.CsvAttendanceStore
import java.text.SimpleDateFormat
import java.util.*

class AttendanceMonthlyActivity : AppCompatActivity() {
    private lateinit var backArrow: ImageView
    private lateinit var forwardArrow: ImageView
    private lateinit var btnDay: Button
    private lateinit var btnWeek: Button
    private lateinit var btnMonth: Button
    private lateinit var tvMonthYear: TextView
    
    private var currentMonth: Calendar = Calendar.getInstance()
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendancemonthly)

        initializeViews()
        setupClickListeners()
        initializeCurrentMonth()
        updateDateDisplay()
        loadMonthlyAttendance()
    }
    
    private fun initializeViews() {
        try {
            // Initialize navigation arrows
            backArrow = findViewById(R.id.backArrow)
            forwardArrow = findViewById(R.id.forwardArrow)
            
            // Initialize filter buttons
            btnDay = findViewById(R.id.btnDay)
            btnWeek = findViewById(R.id.btnWeek)
            btnMonth = findViewById(R.id.btnMonth)
            
            // Initialize date display
            tvMonthYear = findViewById(R.id.tvMonthYear)
            
            Log.d("AttendanceMonthly", "All views initialized successfully")
        } catch (e: Exception) {
            Log.e("AttendanceMonthly", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupClickListeners() {
        try {
            // Top app bar back arrow - go back to Attendance Report page
            backArrow.setOnClickListener {
                Log.d("AttendanceMonthly", "Top back arrow clicked - navigating to AttendanceReportActivity")
                startActivity(Intent(this, AttendanceReportActivity::class.java))
                finish()
            }

            // Forward arrow - allow only up to current month, not beyond
            forwardArrow.setOnClickListener {
                Log.d("AttendanceMonthly", "Forward arrow clicked")
                if (canNavigateToNextMonth()) {
                    navigateToNextMonth()
                } else {
                    Toast.makeText(this, "You are on the latest month", Toast.LENGTH_SHORT).show()
                }
            }
            
            // Filter button click listeners
            btnDay.setOnClickListener {
                Log.d("AttendanceMonthly", "Day button clicked")
                updateButtonStyles(btnDay, btnWeek, btnMonth)
                // Day view functionality removed - AttendanceDayActivity deleted
                Toast.makeText(this, "Day view not available", Toast.LENGTH_SHORT).show()
            }
            
            btnWeek.setOnClickListener {
                Log.d("AttendanceMonthly", "Week button clicked")
                updateButtonStyles(btnWeek, btnDay, btnMonth)
                startActivity(Intent(this, AttendanceWeeklyActivity::class.java))
                Toast.makeText(this, "Opening Week View", Toast.LENGTH_SHORT).show()
            }
            
            btnMonth.setOnClickListener {
                Log.d("AttendanceMonthly", "Month button clicked")
                updateButtonStyles(btnMonth, btnDay, btnWeek)
                Toast.makeText(this, "Already in Month View", Toast.LENGTH_SHORT).show()
            }
            
            Log.d("AttendanceMonthly", "All click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("AttendanceMonthly", "Error setting up click listeners: ${e.message}")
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
            
            Log.d("AttendanceMonthly", "Button styles updated successfully")
        } catch (e: Exception) {
            Log.e("AttendanceMonthly", "Error updating button styles: ${e.message}")
        }
    }
    
    private fun initializeCurrentMonth() {
        // Set to start of current month
        currentMonth = Calendar.getInstance()
        currentMonth.set(Calendar.DAY_OF_MONTH, 1)
        currentMonth.set(Calendar.HOUR_OF_DAY, 0)
        currentMonth.set(Calendar.MINUTE, 0)
        currentMonth.set(Calendar.SECOND, 0)
        currentMonth.set(Calendar.MILLISECOND, 0)
    }
    
    private fun navigateToPreviousMonth() {
        currentMonth.add(Calendar.MONTH, -1)
        updateDateDisplay()
        Log.d("AttendanceMonthly", "Navigated to previous month")
    }
    
    private fun navigateToNextMonth() {
        currentMonth.add(Calendar.MONTH, 1)
        updateDateDisplay()
        Log.d("AttendanceMonthly", "Navigated to next month")
    }
    
    private fun canNavigateToNextMonth(): Boolean {
        val now = Calendar.getInstance()
        val candidate = currentMonth.clone() as Calendar
        candidate.add(Calendar.MONTH, 1)
        // Normalize both to year-month for comparison
        return candidate.get(Calendar.YEAR) < now.get(Calendar.YEAR) ||
                (candidate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                 candidate.get(Calendar.MONTH) <= now.get(Calendar.MONTH))
    }
    
    private fun updateDateDisplay() {
        try {
            val monthYear = monthYearFormat.format(currentMonth.time)
            tvMonthYear.text = monthYear
            
            // Load attendance data for the new month
            loadMonthlyAttendance()
            
            Log.d("AttendanceMonthly", "Date display updated: $monthYear")
        } catch (e: Exception) {
            Log.e("AttendanceMonthly", "Error updating date display: ${e.message}")
        }
    }
    
    private fun loadMonthlyAttendance() {
        try {
            val studentId = intent.getStringExtra("USER_ID") ?: "default_student"
            
            // Get month start and end dates
            val monthStart = Calendar.getInstance()
            monthStart.timeInMillis = currentMonth.timeInMillis
            monthStart.set(Calendar.DAY_OF_MONTH, 1)
            
            val monthEnd = Calendar.getInstance()
            monthEnd.timeInMillis = currentMonth.timeInMillis
            monthEnd.set(Calendar.DAY_OF_MONTH, monthEnd.getActualMaximum(Calendar.DAY_OF_MONTH))
            
            val startDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(monthStart.time)
            val endDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(monthEnd.time)
            
            // Get attendance records for this month
            val monthlyAttendance = CsvAttendanceStore.getAttendanceByDateRange(this, studentId, startDate, endDate)
            
            // Filter to show only late and absent records
            val lateAndAbsentRecords = monthlyAttendance.filter { 
                it.status == "LATE" || it.status == "ABSENT" 
            }
            
            if (lateAndAbsentRecords.isEmpty()) {
                Toast.makeText(this, "Great! No late or absent records for this month.", Toast.LENGTH_SHORT).show()
            } else {
                val summary = "This Month's Late/Absent Records:\n" +
                        lateAndAbsentRecords.joinToString("\n") { record ->
                            "• ${record.date} - ${record.courseId} (${record.status})"
                        }
                Toast.makeText(this, summary, Toast.LENGTH_LONG).show()
            }
            
            Log.d("AttendanceMonthly", "Loaded ${monthlyAttendance.size} attendance records for month $startDate to $endDate")
        } catch (e: Exception) {
            Log.e("AttendanceMonthly", "Error loading monthly attendance: ${e.message}")
            Toast.makeText(this, "Error loading monthly attendance", Toast.LENGTH_SHORT).show()
        }
    }
}


