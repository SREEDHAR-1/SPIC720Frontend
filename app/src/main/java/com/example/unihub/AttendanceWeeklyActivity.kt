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

class AttendanceWeeklyActivity : AppCompatActivity() {
    private lateinit var topBack: ImageView
    private lateinit var backArrow: ImageView
    private lateinit var forwardArrow: ImageView
    private lateinit var btnDay: Button
    private lateinit var btnWeek: Button
    private lateinit var btnMonth: Button
    private lateinit var tvDateRange: TextView
    
    private var currentWeekStart: Calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("MMM d - MMM d, yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendanceweekly)

        initializeViews()
        setupClickListeners()
        initializeCurrentWeek()
        updateDateDisplay()
        loadWeeklyAttendance()
    }
    
    private fun initializeViews() {
        try {
            // Initialize navigation arrows
            topBack = findViewById(R.id.back)
            backArrow = findViewById(R.id.backArrow)
            forwardArrow = findViewById(R.id.forwardArrow)
            
            // Initialize filter buttons
            btnDay = findViewById(R.id.btnDay)
            btnWeek = findViewById(R.id.btnWeek)
            btnMonth = findViewById(R.id.btnMonth)
            
            // Initialize date display
            tvDateRange = findViewById(R.id.tvDateRange)
            
            Log.d("AttendanceWeekly", "All views initialized successfully")
        } catch (e: Exception) {
            Log.e("AttendanceWeekly", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupClickListeners() {
        try {
            // Top back button - go back to Attendance Report page
            topBack.setOnClickListener {
                Log.d("AttendanceWeekly", "Top back clicked - navigating to AttendanceReportActivity")
                startActivity(Intent(this, AttendanceReportActivity::class.java))
                finish()
            }

            // Back arrow click listener - navigate to previous week
            backArrow.setOnClickListener {
                Log.d("AttendanceWeekly", "Back arrow clicked")
                navigateToPreviousWeek()
            }

            // Forward arrow click listener - navigate to next week
            forwardArrow.setOnClickListener {
                Log.d("AttendanceWeekly", "Forward arrow clicked")
                if (canNavigateToNextWeek()) {
                    navigateToNextWeek()
                } else {
                    Toast.makeText(this, "You are on the latest week", Toast.LENGTH_SHORT).show()
                }
            }
            
            // Filter button click listeners
            btnDay.setOnClickListener {
                Log.d("AttendanceWeekly", "Day button clicked")
                updateButtonStyles(btnDay, btnWeek, btnMonth)
                Toast.makeText(this, "Day view is not available", Toast.LENGTH_SHORT).show()
            }
            
            btnWeek.setOnClickListener {
                Log.d("AttendanceWeekly", "Week button clicked")
                updateButtonStyles(btnWeek, btnDay, btnMonth)
                Toast.makeText(this, "Already in Week View", Toast.LENGTH_SHORT).show()
            }
            
            btnMonth.setOnClickListener {
                Log.d("AttendanceWeekly", "Month button clicked")
                updateButtonStyles(btnMonth, btnDay, btnWeek)
                startActivity(Intent(this, AttendanceMonthlyActivity::class.java))
                Toast.makeText(this, "Opening Month View", Toast.LENGTH_SHORT).show()
            }
            
            Log.d("AttendanceWeekly", "All click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("AttendanceWeekly", "Error setting up click listeners: ${e.message}")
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
            
            Log.d("AttendanceWeekly", "Button styles updated successfully")
        } catch (e: Exception) {
            Log.e("AttendanceWeekly", "Error updating button styles: ${e.message}")
        }
    }
    
    private fun initializeCurrentWeek() {
        // Set to start of current week (Monday)
        currentWeekStart = Calendar.getInstance()
        val dayOfWeek = currentWeekStart.get(Calendar.DAY_OF_WEEK)
        val daysToSubtract = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
        currentWeekStart.add(Calendar.DAY_OF_MONTH, -daysToSubtract)
        currentWeekStart.set(Calendar.HOUR_OF_DAY, 0)
        currentWeekStart.set(Calendar.MINUTE, 0)
        currentWeekStart.set(Calendar.SECOND, 0)
        currentWeekStart.set(Calendar.MILLISECOND, 0)
    }
    
    private fun navigateToPreviousWeek() {
        currentWeekStart.add(Calendar.WEEK_OF_YEAR, -1)
        updateDateDisplay()
        Log.d("AttendanceWeekly", "Navigated to previous week")
    }
    
    private fun navigateToNextWeek() {
        currentWeekStart.add(Calendar.WEEK_OF_YEAR, 1)
        updateDateDisplay()
        Log.d("AttendanceWeekly", "Navigated to next week")
    }
    
    private fun canNavigateToNextWeek(): Boolean {
        val now = Calendar.getInstance()
        val startOfThisWeek = Calendar.getInstance()
        val dow = startOfThisWeek.get(Calendar.DAY_OF_WEEK)
        val subtract = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        startOfThisWeek.add(Calendar.DAY_OF_MONTH, -subtract)
        startOfThisWeek.set(Calendar.HOUR_OF_DAY, 0)
        startOfThisWeek.set(Calendar.MINUTE, 0)
        startOfThisWeek.set(Calendar.SECOND, 0)
        startOfThisWeek.set(Calendar.MILLISECOND, 0)

        val candidate = currentWeekStart.clone() as Calendar
        candidate.add(Calendar.WEEK_OF_YEAR, 1)

        // Only allow moving to the next week if it is not beyond the current week
        return candidate.before(startOfThisWeek) || candidate.equals(startOfThisWeek)
    }
    
    private fun updateDateDisplay() {
        try {
            val weekEnd = Calendar.getInstance()
            weekEnd.timeInMillis = currentWeekStart.timeInMillis
            weekEnd.add(Calendar.DAY_OF_MONTH, 6) // Add 6 days to get Sunday
            
            val startDate = dateFormat.format(currentWeekStart.time)
            val endDate = dateFormat.format(weekEnd.time)
            
            // Format: "Aug 5 - Aug 11, 2024"
            val dateRange = "${startDate.split(" - ")[0]} - ${endDate.split(" - ")[1]}"
            tvDateRange.text = dateRange
            
            // Load attendance data for the new week
            loadWeeklyAttendance()
            
            Log.d("AttendanceWeekly", "Date display updated: $dateRange")
        } catch (e: Exception) {
            Log.e("AttendanceWeekly", "Error updating date display: ${e.message}")
        }
    }
    
    private fun loadWeeklyAttendance() {
        try {
            val studentId = intent.getStringExtra("USER_ID") ?: "default_student"
            
            // Get week start and end dates
            val weekEnd = Calendar.getInstance()
            weekEnd.timeInMillis = currentWeekStart.timeInMillis
            weekEnd.add(Calendar.DAY_OF_MONTH, 6)
            
            val startDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currentWeekStart.time)
            val endDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(weekEnd.time)
            
            // Get attendance records for this week
            val weeklyAttendance = CsvAttendanceStore.getAttendanceByDateRange(this, studentId, startDate, endDate)
            
            // Filter to show only late and absent records
            val lateAndAbsentRecords = weeklyAttendance.filter { 
                it.status == "LATE" || it.status == "ABSENT" 
            }
            
            if (lateAndAbsentRecords.isEmpty()) {
                Toast.makeText(this, "Great! No late or absent records for this week.", Toast.LENGTH_SHORT).show()
            } else {
                val summary = "This Week's Late/Absent Records:\n" +
                        lateAndAbsentRecords.joinToString("\n") { record ->
                            "• ${record.date} - ${record.courseId} (${record.status})"
                        }
                Toast.makeText(this, summary, Toast.LENGTH_LONG).show()
            }
            
            Log.d("AttendanceWeekly", "Loaded ${weeklyAttendance.size} attendance records for week $startDate to $endDate")
        } catch (e: Exception) {
            Log.e("AttendanceWeekly", "Error loading weekly attendance: ${e.message}")
            Toast.makeText(this, "Error loading weekly attendance", Toast.LENGTH_SHORT).show()
        }
    }
}


