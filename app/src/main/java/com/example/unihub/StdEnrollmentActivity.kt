package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.unihub.utils.CsvCourseStore
import com.google.firebase.auth.FirebaseAuth

class StdEnrollmentActivity : AppCompatActivity() {
    
    private lateinit var backArrow: ImageView
    private lateinit var screenTitle: TextView
    private lateinit var tvSlot: TextView
    private lateinit var slotInfoText: TextView
    private lateinit var etSearch: EditText
    private lateinit var confirmButton: Button
    private lateinit var selectedSlotsText: TextView
    
    // Course containers and buttons
    private lateinit var courseContainer1: LinearLayout
    private lateinit var courseContainer2: LinearLayout
    private lateinit var courseContainer3: LinearLayout
    private lateinit var courseContainer4: LinearLayout
    private lateinit var courseContainer5: LinearLayout
    private lateinit var courseContainer6: LinearLayout
    
    private lateinit var requestEnrollmentBtn1: Button
    private lateinit var requestEnrollmentBtn2: Button
    private lateinit var requestEnrollmentBtn3: Button
    private lateinit var requestEnrollmentBtn4: Button
    private lateinit var requestEnrollmentBtn5: Button
    private lateinit var requestEnrollmentBtn6: Button
    
    private var selectedSlot: String? = null
    private var selectedCourse: String? = null
    private var selectedCourseContainer: LinearLayout? = null
    private var availableCourses: List<com.example.unihub.utils.Course> = emptyList()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stdenrollment)
        
        Log.d("StdEnrollment", "StdEnrollmentActivity created successfully")
        
        // Get selected slot from intent
        selectedSlot = intent.getStringExtra("selected_slot")
        val slotDetails = intent.getStringExtra("slot_details")
        val slotTime = intent.getStringExtra("slot_time")
        val slotSubject = intent.getStringExtra("slot_subject")
        val slotProfessor = intent.getStringExtra("slot_professor")
        val slotRoom = intent.getStringExtra("slot_room")
        val slotAvailable = intent.getStringExtra("slot_available")
        
        // Get student data from intent
        val studentId = intent.getStringExtra("USER_ID")
        val studentName = intent.getStringExtra("FULL_NAME")
        Log.d("StdEnrollment", "Received student data - ID: $studentId, Name: $studentName")
        
        initializeViews()
        loadAvailableCourses()
        setupClickListeners()
        updateSlotInfo(selectedSlot, slotDetails, slotTime, slotSubject, slotProfessor, slotRoom, slotAvailable)
        initializeUI()
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh courses when returning to this activity
        // This ensures any changes made to the CSV file are reflected
        loadAvailableCourses()
    }
    
    private fun initializeViews() {
        try {
            backArrow = findViewById(R.id.backArrow)
            screenTitle = findViewById(R.id.screenTitle)
            tvSlot = findViewById(R.id.tvSlot)
            slotInfoText = findViewById(R.id.slotInfoText)
            etSearch = findViewById(R.id.etSearch)
            confirmButton = findViewById(R.id.confirmButton)
            selectedSlotsText = findViewById(R.id.selectedSlotsText)
            
            // Course containers
            courseContainer1 = findViewById(R.id.courseContainer1)
            courseContainer2 = findViewById(R.id.courseContainer2)
            courseContainer3 = findViewById(R.id.courseContainer3)
            courseContainer4 = findViewById(R.id.courseContainer4)
            courseContainer5 = findViewById(R.id.courseContainer5)
            courseContainer6 = findViewById(R.id.courseContainer6)
            
            // Enrollment buttons
            requestEnrollmentBtn1 = findViewById(R.id.requestEnrollmentBtn1)
            requestEnrollmentBtn2 = findViewById(R.id.requestEnrollmentBtn2)
            requestEnrollmentBtn3 = findViewById(R.id.requestEnrollmentBtn3)
            requestEnrollmentBtn4 = findViewById(R.id.requestEnrollmentBtn4)
            requestEnrollmentBtn5 = findViewById(R.id.requestEnrollmentBtn5)
            requestEnrollmentBtn6 = findViewById(R.id.requestEnrollmentBtn6)
            
            Log.d("StdEnrollment", "Views initialized successfully")
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadAvailableCourses() {
        try {
            availableCourses = CsvCourseStore.getCourses(this)
            Log.d("StdEnrollment", "Loaded ${availableCourses.size} available courses")
            
            // Update course containers with real course data
            updateCourseContainers()
            
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error loading courses: ${e.message}")
            Toast.makeText(this, "Error loading courses", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun updateCourseContainers() {
        try {
            val containers = listOf(courseContainer1, courseContainer2, courseContainer3, 
                                  courseContainer4, courseContainer5, courseContainer6)
            
            val buttons = listOf(requestEnrollmentBtn1, requestEnrollmentBtn2, requestEnrollmentBtn3,
                               requestEnrollmentBtn4, requestEnrollmentBtn5, requestEnrollmentBtn6)
            
            // Hide all containers first
            containers.forEach { it.visibility = View.GONE }
            
            // Show available courses
            availableCourses.take(6).forEachIndexed { index, course ->
                if (index < containers.size) {
                    val container = containers[index]
                    val button = buttons[index]
                    
                    container.visibility = View.VISIBLE
                    
                    // Update course information in the container
                    updateCourseContainerInfo(container, course)
                    
                    // Set up click listeners
                    container.setOnClickListener { selectCourse(course.courseId, container) }
                    button.setOnClickListener { selectCourse(course.courseId, container) }
                }
            }
            
            Log.d("StdEnrollment", "Updated ${availableCourses.size} course containers")
            
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error updating course containers: ${e.message}")
        }
    }
    
    private fun updateCourseContainerInfo(container: LinearLayout, course: com.example.unihub.utils.Course) {
        try {
            // Since the layout doesn't have individual TextView IDs for course details,
            // we'll just log the course information for now
            Log.d("StdEnrollment", "Course loaded: ${course.courseId} - ${course.courseName} (${course.credits} credits, ${course.seats} seats) - ${course.facultyName}")
            
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error updating course container info: ${e.message}")
        }
    }

    private fun initializeUI() {
        try {
            // Initialize confirm button as disabled
            confirmButton.isEnabled = false
            confirmButton.backgroundTintList = ContextCompat.getColorStateList(this, android.R.color.darker_gray)
            
            // Set initial selected slots text
            selectedSlotsText.text = "0/1 course selected"
            
            Log.d("StdEnrollment", "UI initialized successfully")
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error initializing UI: ${e.message}")
        }
    }
    
    private fun setupClickListeners() {
        try {
            backArrow.setOnClickListener {
                Log.d("StdEnrollment", "Back button clicked")
                finish()
            }
            
            // Confirm button
            confirmButton.setOnClickListener {
                Log.d("StdEnrollment", "Confirm button clicked")
                confirmEnrollment()
            }
            
            Log.d("StdEnrollment", "Click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error setting up click listeners: ${e.message}")
            Toast.makeText(this, "Error setting up click listeners", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun updateSlotInfo(slot: String?, slotDetails: String?, slotTime: String?, slotSubject: String?, slotProfessor: String?, slotRoom: String?, slotAvailable: String?) {
        try {
            if (slot != null) {
                tvSlot.text = "Slot $slot"
                Log.d("StdEnrollment", "Updated slot info: Slot $slot")
            }
            if (slotDetails != null) {
                Log.d("StdEnrollment", "Slot details: $slotDetails")
            }
            if (slotTime != null) {
                Log.d("StdEnrollment", "Slot time: $slotTime")
            }
            if (slotSubject != null) {
                Log.d("StdEnrollment", "Slot subject: $slotSubject")
            }
            if (slotProfessor != null) {
                Log.d("StdEnrollment", "Slot professor: $slotProfessor")
            }
            if (slotRoom != null) {
                Log.d("StdEnrollment", "Slot room: $slotRoom")
            }
            if (slotAvailable != null) {
                Log.d("StdEnrollment", "Slot available: $slotAvailable")
            }
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error updating slot info: ${e.message}")
        }
    }
    
    private fun selectCourse(courseId: String, container: LinearLayout) {
        try {
            Log.d("StdEnrollment", "Course $courseId selected")
            
            // Find the course details
            val course = availableCourses.find { it.courseId == courseId }
            if (course == null) {
                Toast.makeText(this, "Course not found", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Check if course has available seats
            if (course.seats <= 0) {
                Toast.makeText(this, "Course is full. No seats available.", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Reset all course containers and buttons
            resetAllCourseContainers()
            
            // Set selected course
            selectedCourse = courseId
            selectedCourseContainer = container
            
            // Highlight selected course
            container.alpha = 1.0f
            container.setBackgroundResource(R.drawable.enrollmentbg)
            
            // Update the selected course's button to "Selected"
            updateSelectedCourseButton(courseId)
            
            // Update selected slots text
            selectedSlotsText.text = "1/1 course selected"
            
            // Enable confirm button
            confirmButton.isEnabled = true
            
            Toast.makeText(this, "Course $courseId selected", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error selecting course: ${e.message}")
            Toast.makeText(this, "Error selecting course", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun resetAllCourseContainers() {
        try {
            val allContainers = listOf(courseContainer1, courseContainer2, courseContainer3, 
                                     courseContainer4, courseContainer5, courseContainer6)
            
            val allButtons = listOf(requestEnrollmentBtn1, requestEnrollmentBtn2, requestEnrollmentBtn3,
                                  requestEnrollmentBtn4, requestEnrollmentBtn5, requestEnrollmentBtn6)
            
            allContainers.forEach { container ->
                container.alpha = 0.7f
                container.setBackgroundResource(R.drawable.enrollmentbg)
            }
            
            // Reset all buttons to "Select Course"
            allButtons.forEach { button ->
                button.text = "Select Course"
                button.backgroundTintList = ContextCompat.getColorStateList(this, android.R.color.holo_blue_bright)
            }
            
            selectedCourse = null
            selectedCourseContainer = null
            
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error resetting course containers: ${e.message}")
        }
    }
    
    private fun updateSelectedCourseButton(courseId: String) {
        try {
            // Find the course index in available courses
            val courseIndex = availableCourses.indexOfFirst { it.courseId == courseId }
            if (courseIndex == -1) return
            
            val buttons = listOf(requestEnrollmentBtn1, requestEnrollmentBtn2, requestEnrollmentBtn3,
                               requestEnrollmentBtn4, requestEnrollmentBtn5, requestEnrollmentBtn6)
            
            if (courseIndex < buttons.size) {
                val selectedButton = buttons[courseIndex]
                selectedButton.text = "Selected"
                selectedButton.backgroundTintList = ContextCompat.getColorStateList(this, android.R.color.darker_gray)
            }
            
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error updating selected course button: ${e.message}")
        }
    }
    
    // requestEnrollment method removed - now handled by selectCourse
    
    private fun confirmEnrollment() {
        try {
            if (selectedCourse == null) {
                Toast.makeText(this, "Please select a course first", Toast.LENGTH_SHORT).show()
                return
            }
            
            val slotInfo = if (selectedSlot != null) "Slot $selectedSlot" else "Selected Slot"
            
            AlertDialog.Builder(this)
                .setTitle("Confirm Enrollment")
                .setMessage("""
                    Slot: $slotInfo
                    Course: $selectedCourse
                    
                    Are you sure you want to enroll in this course?
                """.trimIndent())
                .setPositiveButton("Confirm Enrollment") { _, _ ->
                    processEnrollmentConfirmation()
                }
                .setNegativeButton("Cancel", null)
                .show()
                
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error confirming enrollment: ${e.message}")
            Toast.makeText(this, "Error confirming enrollment", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun processEnrollmentConfirmation() {
        try {
            Log.d("StdEnrollment", "=== PROCESSING ENROLLMENT CONFIRMATION ===")
            Log.d("StdEnrollment", "Selected course: $selectedCourse")
            
            // Get student info from intent
            val studentId = intent.getStringExtra("USER_ID") ?: ""
            val studentName = intent.getStringExtra("FULL_NAME") ?: "Unknown Student"
            
            Log.d("StdEnrollment", "Student data - ID: '$studentId', Name: '$studentName'")
            
            if (studentId.isEmpty()) {
                Log.e("StdEnrollment", "Student ID is empty - checking all intent extras")
                val allKeys = intent.extras?.keySet() ?: emptySet()
                Log.e("StdEnrollment", "Available intent keys: $allKeys")
                Toast.makeText(this, "Student information not found. Please try logging in again.", Toast.LENGTH_LONG).show()
                return
            }
            
            // Get course details from available courses
            val course = availableCourses.find { it.courseId == selectedCourse }
            if (course == null) {
                Log.e("StdEnrollment", "Course not found in available courses: $selectedCourse")
                Log.d("StdEnrollment", "Available courses: ${availableCourses.map { it.courseId }}")
                Toast.makeText(this, "Course not found", Toast.LENGTH_SHORT).show()
                return
            }
            
            Log.d("StdEnrollment", "Found course: ${course.courseName} (${course.seats} seats available)")
            
            // Check if course still has available seats
            if (course.seats <= 0) {
                Log.e("StdEnrollment", "Course is full: ${course.courseId} (${course.seats} seats)")
                Toast.makeText(this, "Course is full. No seats available.", Toast.LENGTH_SHORT).show()
                return
            }
            
            Log.d("StdEnrollment", "Submitting course request to CsvCourseStore...")
            
            // Get register number from intent
            val registerNumber = intent.getStringExtra("REGISTER_NUMBER") ?: "000000000"
            
            // Submit course request to CSV
            val success = CsvCourseStore.submitCourseRequest(
                context = this,
                studentId = studentId,
                studentName = studentName,
                registerNumber = registerNumber,
                courseId = course.courseId,
                courseName = course.courseName,
                slotSelection = selectedSlot ?: "TBA"
            )
            
            Log.d("StdEnrollment", "CsvCourseStore.submitCourseRequest returned: $success")
            
            // Debug: Check CSV file contents after submission
            CsvCourseStore.debugCsvFile(this)
            
            if (success) {
                Log.d("StdEnrollment", "Course request submitted successfully")
                Toast.makeText(this, "Course request submitted for ${course.courseName}!\nStatus: Pending Faculty Approval", Toast.LENGTH_LONG).show()
                
                // Navigate back to dashboard
                finish()
            } else {
                Log.e("StdEnrollment", "Failed to submit course request")
                Toast.makeText(this, "Failed to submit course request. Course may be full.", Toast.LENGTH_SHORT).show()
            }
            
        } catch (e: Exception) {
            Log.e("StdEnrollment", "Error processing course request: ${e.message}")
            Log.e("StdEnrollment", "Exception details: ${e.stackTraceToString()}")
            Toast.makeText(this, "Error processing course request", Toast.LENGTH_SHORT).show()
        }
    }
}


