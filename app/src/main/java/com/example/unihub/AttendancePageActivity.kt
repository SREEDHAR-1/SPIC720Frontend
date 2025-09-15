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

class AttendancePageActivity : AppCompatActivity() {

    // UI Components
    private lateinit var ivBackArrow: ImageView
    private lateinit var tvScreenTitle: TextView
    private lateinit var btnDay: Button
    private lateinit var btnWeek: Button
    private lateinit var btnMonth: Button
    private lateinit var tvSectionTitle: TextView

    // Course attendance data
    private lateinit var tvCourseCodeCs301: TextView
    private lateinit var tvCourseNameCs301: TextView
    private lateinit var tvPercentageCs301: TextView
    private lateinit var tvAttendedCs301: TextView
    private lateinit var tvLateCs301: TextView
    private lateinit var tvAbsentCs301: TextView
    private lateinit var tvTotalCs301: TextView

    private lateinit var tvCourseCodeCs302: TextView
    private lateinit var tvCourseNameCs302: TextView
    private lateinit var tvPercentageCs302: TextView
    private lateinit var tvAttendedCs302: TextView
    private lateinit var tvLateCs302: TextView
    private lateinit var tvAbsentCs302: TextView
    private lateinit var tvTotalCs302: TextView

    private lateinit var tvCourseCodeCs303: TextView
    private lateinit var tvCourseNameCs303: TextView
    private lateinit var tvPercentageCs303: TextView
    private lateinit var tvAttendedCs303: TextView
    private lateinit var tvLateCs303: TextView
    private lateinit var tvAbsentCs303: TextView
    private lateinit var tvTotalCs303: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendancepage)

        initializeViews()
        setupClickListeners()
        loadCourseAttendance()
    }

    private fun initializeViews() {
        try {
            // Header views
            ivBackArrow = findViewById(R.id.iv_back_arrow)
            tvScreenTitle = findViewById(R.id.tv_screen_title)
            tvSectionTitle = findViewById(R.id.tv_section_title)
            
            // Filter buttons
            btnDay = findViewById(R.id.btnDay)
            btnWeek = findViewById(R.id.btnWeek)
            btnMonth = findViewById(R.id.btnMonth)
            
            // Course 1 (PHY301) views
            tvCourseCodeCs301 = findViewById(R.id.tv_course_code_cs301)
            tvCourseNameCs301 = findViewById(R.id.tv_course_name_cs301)
            tvPercentageCs301 = findViewById(R.id.tv_percentage_cs301)
            tvAttendedCs301 = findViewById(R.id.tv_attended_cs301)
            tvLateCs301 = findViewById(R.id.tv_late_cs301)
            tvAbsentCs301 = findViewById(R.id.tv_absent_cs301)
            tvTotalCs301 = findViewById(R.id.tv_total_cs301)
            
            // Course 2 (ENG202) views
            tvCourseCodeCs302 = findViewById(R.id.tv_course_code_cs302)
            tvCourseNameCs302 = findViewById(R.id.tv_course_name_cs302)
            tvPercentageCs302 = findViewById(R.id.tv_percentage_cs302)
            tvAttendedCs302 = findViewById(R.id.tv_attended_cs302)
            tvLateCs302 = findViewById(R.id.tv_late_cs302)
            tvAbsentCs302 = findViewById(R.id.tv_absent_cs302)
            tvTotalCs302 = findViewById(R.id.tv_total_cs302)
            
            // Course 3 (CS101) views
            tvCourseCodeCs303 = findViewById(R.id.tv_course_code_cs303)
            tvCourseNameCs303 = findViewById(R.id.tv_course_name_cs303)
            tvPercentageCs303 = findViewById(R.id.tv_percentage_cs303)
            tvAttendedCs303 = findViewById(R.id.tv_attended_cs303)
            tvLateCs303 = findViewById(R.id.tv_late_cs303)
            tvAbsentCs303 = findViewById(R.id.tv_absent_cs303)
            tvTotalCs303 = findViewById(R.id.tv_total_cs303)
            
            Log.d("AttendancePage", "All views initialized successfully")
        } catch (e: Exception) {
            Log.e("AttendancePage", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupClickListeners() {
        try {
            // Back arrow click listener
            ivBackArrow.setOnClickListener {
                Log.d("AttendancePage", "Back button clicked")
                finish() // Go back to previous activity
            }

            btnDay.setOnClickListener {
                Log.d("AttendancePage", "Day button clicked")
                updateButtonStyles(btnDay, btnWeek, btnMonth)
                // Day view functionality removed - AttendanceDayActivity deleted
                Toast.makeText(this, "Day view not available", Toast.LENGTH_SHORT).show()
            }

            btnWeek.setOnClickListener {
                Log.d("AttendancePage", "Week button clicked")
                updateButtonStyles(btnWeek, btnDay, btnMonth)
                val intent = Intent(this, AttendanceWeeklyActivity::class.java)
                passUserData(intent)
                startActivity(intent)
                Toast.makeText(this, "Opening Week View", Toast.LENGTH_SHORT).show()
            }

            btnMonth.setOnClickListener {
                Log.d("AttendancePage", "Month button clicked")
                updateButtonStyles(btnMonth, btnDay, btnWeek)
                val intent = Intent(this, AttendanceMonthlyActivity::class.java)
                passUserData(intent)
                startActivity(intent)
                Toast.makeText(this, "Opening Month View", Toast.LENGTH_SHORT).show()
            }

            Log.d("AttendancePage", "All click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("AttendancePage", "Error setting up click listeners: ${e.message}")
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
            
            Log.d("AttendancePage", "Button styles updated successfully")
        } catch (e: Exception) {
            Log.e("AttendancePage", "Error updating button styles: ${e.message}")
        }
    }

    private fun loadCourseAttendance() {
        try {
            val studentId = intent.getStringExtra("USER_ID") ?: "default_student"
            
            // Load attendance data for each course
            loadCourseData("PHY301", "Quantum Physics", tvCourseCodeCs301, tvCourseNameCs301, 
                          tvPercentageCs301, tvAttendedCs301, tvLateCs301, tvAbsentCs301, tvTotalCs301)
            
            loadCourseData("ENG202", "Technical Writing", tvCourseCodeCs302, tvCourseNameCs302, 
                          tvPercentageCs302, tvAttendedCs302, tvLateCs302, tvAbsentCs302, tvTotalCs302)
            
            loadCourseData("CS101", "Introduction to Computer Science", tvCourseCodeCs303, tvCourseNameCs303, 
                          tvPercentageCs303, tvAttendedCs303, tvLateCs303, tvAbsentCs303, tvTotalCs303)
            
            Log.d("AttendancePage", "Course attendance data loaded successfully")
        } catch (e: Exception) {
            Log.e("AttendancePage", "Error loading course attendance: ${e.message}")
            Toast.makeText(this, "Error loading attendance data", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadCourseData(courseId: String, courseName: String, 
                              codeView: TextView, nameView: TextView, percentageView: TextView,
                              attendedView: TextView, lateView: TextView, absentView: TextView, totalView: TextView) {
        try {
            // Set course information
            codeView.text = courseId
            nameView.text = courseName
            
            // Get attendance records for this course
            val studentId = intent.getStringExtra("USER_ID") ?: "default_student"
            val courseAttendance = CsvAttendanceStore.getAttendanceByCourse(this, studentId, courseId)
            
            val attended = courseAttendance.count { it.status == "PRESENT" }
            val late = courseAttendance.count { it.status == "LATE" }
            val absent = courseAttendance.count { it.status == "ABSENT" }
            val total = courseAttendance.size
            
            // Calculate percentage
            val percentage = if (total > 0) {
                ((attended + late).toDouble() / total * 100).toInt()
            } else {
                0
            }
            
            // Update UI
            percentageView.text = "$percentage%"
            attendedView.text = attended.toString()
            lateView.text = late.toString()
            absentView.text = absent.toString()
            totalView.text = total.toString()
            
            // Set color based on percentage
            val color = when {
                percentage >= 90 -> resources.getColor(android.R.color.holo_green_dark, null)
                percentage >= 75 -> resources.getColor(android.R.color.holo_orange_light, null)
                else -> resources.getColor(android.R.color.holo_red_dark, null)
            }
            percentageView.setTextColor(color)
            
            Log.d("AttendancePage", "Course $courseId: $attended attended, $late late, $absent absent, $total total ($percentage%)")
        } catch (e: Exception) {
            Log.e("AttendancePage", "Error loading data for course $courseId: ${e.message}")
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
