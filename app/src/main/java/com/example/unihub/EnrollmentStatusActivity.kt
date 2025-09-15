package com.example.unihub

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.unihub.utils.CsvCourseStore

class EnrollmentStatusActivity : AppCompatActivity() {
    
    private lateinit var backButton: ImageView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enrollementstatus)
        
        Log.d("EnrollmentStatus", "EnrollmentStatusActivity created successfully")
        
        initializeViews()
        setupClickListeners()
        loadCourseRequests()
    }
    
    private fun initializeViews() {
        try {
            backButton = findViewById(R.id.backButton)
            Log.d("EnrollmentStatus", "Views initialized successfully")
        } catch (e: Exception) {
            Log.e("EnrollmentStatus", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupClickListeners() {
        try {
            backButton.setOnClickListener {
                Log.d("EnrollmentStatus", "Back button clicked")
                finish()
            }
            Log.d("EnrollmentStatus", "Click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("EnrollmentStatus", "Error setting up click listeners: ${e.message}")
            Toast.makeText(this, "Error setting up click listeners", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadCourseRequests() {
        try {
            val studentId = intent.getStringExtra("USER_ID") ?: "default_student"
            val courseRequests = CsvCourseStore.getStudentRequests(this, studentId)
            
            // Get approved courses for the student
            val approvedCourses = CsvCourseStore.getApprovedCoursesForStudent(this, studentId)
            Log.d("EnrollmentStatus", "Found ${approvedCourses.size} approved courses for student $studentId")
            
            if (courseRequests.isEmpty() && approvedCourses.isEmpty()) {
                Toast.makeText(this, "No course requests or approved courses found. Please enroll in courses first.", Toast.LENGTH_LONG).show()
                return
            }
            
            // Display course requests and approved courses
            val requestSummary = courseRequests.joinToString("\n") { request ->
                "• ${request.courseId} - ${request.courseName}\n  Register: ${request.registerNumber}\n  Slot: ${request.slotSelection}\n  Status: ${request.status}\n  Date: ${request.requestDate}"
            }
            
            val approvedSummary = approvedCourses.joinToString("\n") { course ->
                "✅ ${course.courseId} - ${course.courseName}\n  Faculty: ${course.facultyName}\n  Credits: ${course.credits}\n  Slot: ${course.slot}\n  Type: ${course.courseType}"
            }
            
            val message = "Your Course Requests:\n\n$requestSummary\n\nApproved Courses (My Courses):\n\n$approvedSummary"
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            
            // Update static course cards with actual data if available
            updateCourseCards(courseRequests, approvedCourses)
            
            Log.d("EnrollmentStatus", "Loaded ${courseRequests.size} course requests and ${approvedCourses.size} approved courses for student $studentId")
        } catch (e: Exception) {
            Log.e("EnrollmentStatus", "Error loading course requests: ${e.message}")
            Toast.makeText(this, "Error loading course requests", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun updateCourseCards(courseRequests: List<com.example.unihub.utils.CourseRequest>, approvedCourses: List<com.example.unihub.utils.Course> = emptyList()) {
        try {
            // Show approved requests in toast
            val approvedRequests = courseRequests.filter { it.status == "APPROVED" }
            if (approvedRequests.isNotEmpty()) {
                val approvedMessage = "Your Enrolled Courses:\n" + approvedRequests.joinToString("\n") { 
                    "• ${it.courseId} - ${it.courseName} (Enrolled)" 
                }
                Toast.makeText(this, approvedMessage, Toast.LENGTH_LONG).show()
            }
            
            // Show pending requests in toast
            val pendingRequests = courseRequests.filter { it.status == "PENDING" }
            if (pendingRequests.isNotEmpty()) {
                val pendingMessage = "Pending Requests:\n" + pendingRequests.joinToString("\n") { 
                    "• ${it.courseId} - ${it.courseName} (Awaiting Approval)" 
                }
                Toast.makeText(this, pendingMessage, Toast.LENGTH_LONG).show()
            }
            
            // Show rejected requests in toast
            val rejectedRequests = courseRequests.filter { it.status == "REJECTED" }
            if (rejectedRequests.isNotEmpty()) {
                val rejectedMessage = "Rejected Requests:\n" + rejectedRequests.joinToString("\n") { 
                    "• ${it.courseId} - ${it.courseName} (Rejected)" 
                }
                Toast.makeText(this, rejectedMessage, Toast.LENGTH_LONG).show()
            }
            
        } catch (e: Exception) {
            Log.e("EnrollmentStatus", "Error updating course cards: ${e.message}")
        }
    }
}


