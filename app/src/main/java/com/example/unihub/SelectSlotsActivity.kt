package com.example.unihub

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import android.content.Intent
import android.view.View
import android.widget.LinearLayout
import android.widget.ImageView
import com.example.unihub.utils.CsvCourseStore

class SelectSlotsActivity : AppCompatActivity() {
    
    // UI Components
    private lateinit var backButton: ImageView
    private lateinit var confirmSelectionButton: Button
    private lateinit var slotSelectionTitle: TextView
    private lateinit var selectSlotsHeader: TextView
    private lateinit var selectPreferredTimeSlot: TextView
    
    // Slot Buttons
    private lateinit var slotAButton: Button
    private lateinit var slotBButton: Button
    private lateinit var slotCButton: Button
    private lateinit var slotDButton: Button
    private lateinit var slotEButton: Button
    private lateinit var slotFButton: Button
    private lateinit var slotGButton: Button
    private lateinit var slotHButton: Button
    
    // Slot Layouts
    private lateinit var slotALayout: View
    private lateinit var slotBLayout: View
    private lateinit var slotCLayout: View
    private lateinit var slotDLayout: View
    private lateinit var slotELayout: View
    private lateinit var slotFLayout: View
    private lateinit var slotGLayout: View
    private lateinit var slotHLayout: View
    
    // Slot Details
    private var selectedSlot: String? = null
    private var selectedSlotDetails: SlotDetails? = null
    
    // Course Details Views - Removed as not shown in image
    
    // Slot data
    private val slotDetailsMap = mapOf(
        "A" to SlotDetails(
            slotName = "Slot A",
            time = "8:00 AM - 9:30 AM",
            subject = "Introduction to Computer Science",
            professor = "Dr. Sarah Johnson",
            room = "Room 101",
            capacity = "30 students",
            available = "25/30 Seats",
            description = "Core mathematics course covering advanced calculus and linear algebra.",
            courseCode = "CS101",
            credits = "4 Credits",
            courseType = "Core"
        ),
        "B" to SlotDetails(
            slotName = "Slot B",
            time = "10:00 AM - 11:30 AM",
            subject = "Advanced Calculus",
            professor = "Prof. Michael Chen",
            room = "Room 205",
            capacity = "30 students",
            available = "28/30 Seats",
            description = "Introduction to programming concepts and software development.",
            courseCode = "MATH201",
            credits = "4 Credits",
            courseType = "Core"
        ),
        "C" to SlotDetails(
            slotName = "Slot C",
            time = "12:00 PM - 1:30 PM",
            subject = "Quantum Physics",
            professor = "Dr. Emily Brown",
            room = "Lab 301",
            capacity = "20 students",
            available = "15/20 Seats",
            description = "Hands-on physics experiments and laboratory techniques.",
            courseCode = "PHY301",
            credits = "4 Credits",
            courseType = "Elective"
        ),
        "D" to SlotDetails(
            slotName = "Slot D",
            time = "2:00 PM - 3:30 PM",
            subject = "Technical Writing",
            professor = "Prof. David Wilson",
            room = "Room 150",
            capacity = "25 students",
            available = "0/25 Seats",
            description = "Study of classic and contemporary English literature.",
            courseCode = "ENG202",
            credits = "4 Credits",
            courseType = "Elective"
        ),
        "E" to SlotDetails(
            slotName = "Slot E",
            time = "4:00 PM - 5:30 PM",
            subject = "Introduction to Biology",
            professor = "Dr. Rachel Green",
            room = "Room 210",
            capacity = "30 students",
            available = "18/30 Seats",
            description = "Advanced programming concepts and algorithm design.",
            courseCode = "BIO150",
            credits = "4 Credits",
            courseType = "Core"
        ),
        "F" to SlotDetails(
            slotName = "Slot F",
            time = "6:00 PM - 7:30 PM",
            subject = "Technical English",
            professor = "Prof. Lisa Anderson",
            room = "Room 180",
            capacity = "30 students",
            available = "22/30 Seats",
            description = "Introduction to business principles and management strategies.",
            courseCode = "ENG301",
            credits = "3 Credits",
            courseType = "Elective"
        ),
        "G" to SlotDetails(
            slotName = "Slot G",
            time = "8:00 PM - 9:30 PM",
            subject = "Data Structures & Algorithms",
            professor = "Dr. Anna Martinez",
            room = "Lab 401",
            capacity = "28 students",
            available = "5/28 Seats",
            description = "Practical chemistry experiments and laboratory safety.",
            courseCode = "CS301",
            credits = "4 Credits",
            courseType = "Core"
        ),
        "H" to SlotDetails(
            slotName = "Slot H",
            time = "10:00 PM - 11:30 PM",
            subject = "Digital Marketing",
            professor = "Prof. James Brown",
            room = "Room 120",
            capacity = "32 students",
            available = "22/32 Seats",
            description = "Modern digital marketing strategies and online advertising.",
            courseCode = "MKT201",
            credits = "3 Credits",
            courseType = "Elective"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_selectslots)
        
        Log.d("SelectSlots", "SelectSlotsActivity created successfully")
        
        // Log received student data
        val studentId = intent.getStringExtra("USER_ID")
        val studentName = intent.getStringExtra("FULL_NAME")
        Log.d("SelectSlots", "Received student data - ID: $studentId, Name: $studentName")

        initializeViews()
        setupClickListeners()
        updateSlotAvailability()
        initializeUI()
    }
    
    private fun initializeViews() {
        try {
            // Navigation
            backButton = findViewById(R.id.backButton)
            
            // Headers
            slotSelectionTitle = findViewById(R.id.slotSelectionTitle)
            selectSlotsHeader = findViewById(R.id.selectSlotsHeader)
            selectPreferredTimeSlot = findViewById(R.id.selectPreferredTimeSlot)
            
            // Buttons
            confirmSelectionButton = findViewById(R.id.confirmSelectionButton)
            slotAButton = findViewById(R.id.slotA_button)
            slotBButton = findViewById(R.id.slotB_button)
            slotCButton = findViewById(R.id.slotC_button)
            slotDButton = findViewById(R.id.slotD_button)
            slotEButton = findViewById(R.id.slotE_button)
            slotFButton = findViewById(R.id.slotF_button)
            slotGButton = findViewById(R.id.slotG_button)
            slotHButton = findViewById(R.id.slotH_button)
            
            // Layouts
            slotALayout = findViewById(R.id.slotA_layout)
            slotBLayout = findViewById(R.id.slotB_layout)
            slotCLayout = findViewById(R.id.slotC_layout)
            slotDLayout = findViewById(R.id.slotD_layout)
            slotELayout = findViewById(R.id.slotE_layout)
            slotFLayout = findViewById(R.id.slotF_layout)
            slotGLayout = findViewById(R.id.slotG_layout)
            slotHLayout = findViewById(R.id.slotH_layout)
            
            // Course Details Views - Removed as not shown in image
            
            Log.d("SelectSlots", "All views initialized successfully")
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupClickListeners() {
        try {
            // Back button
            backButton.setOnClickListener {
                Log.d("SelectSlots", "Back button clicked")
                finish()
            }
            
            // Slot selection listeners
            slotAButton.setOnClickListener { selectSlot("A", slotAButton, slotALayout) }
            slotBButton.setOnClickListener { selectSlot("B", slotBButton, slotBLayout) }
            slotCButton.setOnClickListener { selectSlot("C", slotCButton, slotCLayout) }
            slotDButton.setOnClickListener { selectSlot("D", slotDButton, slotDLayout) }
            slotEButton.setOnClickListener { selectSlot("E", slotEButton, slotELayout) }
            slotFButton.setOnClickListener { selectSlot("F", slotFButton, slotFLayout) }
            slotGButton.setOnClickListener { selectSlot("G", slotGButton, slotGLayout) }
            slotHButton.setOnClickListener { selectSlot("H", slotHButton, slotHLayout) }
            
            // Confirm selection
            confirmSelectionButton.setOnClickListener {
                Log.d("SelectSlots", "Confirm selection clicked")
                confirmSelection()
            }
            
            Log.d("SelectSlots", "All click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error setting up click listeners: ${e.message}")
            Toast.makeText(this, "Error setting up click listeners", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun selectSlot(slotId: String, button: Button, layout: View) {
        try {
            Log.d("SelectSlots", "Slot $slotId selected")
            
            // Reset all slots to unselected state
            resetAllSlots()
            
            // Set selected slot
            selectedSlot = slotId
            selectedSlotDetails = slotDetailsMap[slotId]
            
            if (selectedSlotDetails == null) {
                Log.e("SelectSlots", "No details found for slot $slotId")
                Toast.makeText(this, "No details found for slot $slotId", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Update selected slot appearance
            button.text = "Selected"
            button.backgroundTintList = ContextCompat.getColorStateList(this, R.color.green)
            layout.alpha = 1.0f
            
            // Enable confirm button
            confirmSelectionButton.isEnabled = true
            confirmSelectionButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.blue)
            
            // Show slot details
            // Course details not shown in image
            
            Toast.makeText(this, "Slot $slotId selected", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error selecting slot: ${e.message}")
            Toast.makeText(this, "Error selecting slot: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun resetAllSlots() {
        try {
            val allButtons = listOf(slotAButton, slotBButton, slotCButton, slotDButton, 
                                  slotEButton, slotFButton, slotGButton, slotHButton)
            val allLayouts = listOf(slotALayout, slotBLayout, slotCLayout, slotDLayout,
                                  slotELayout, slotFLayout, slotGLayout, slotHLayout)
            
            allButtons.forEach { button ->
                button.text = "Select"
                button.backgroundTintList = ContextCompat.getColorStateList(this, R.color.blue)
            }
            
            allLayouts.forEach { layout ->
                layout.alpha = 0.7f
            }
            
            // Hide course details container
            // Course details container removed
            
            selectedSlot = null
            selectedSlotDetails = null
            
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error resetting slots: ${e.message}")
        }
    }
    
    // showSlotDetails method removed as course details not shown in image
    
    private fun updateSlotAvailability() {
        try {
            // Load courses for each slot dynamically
            loadCoursesForSlots()
            Log.d("SelectSlots", "Slot availability updated with real course data")
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error updating slot availability: ${e.message}")
        }
    }
    
    private fun loadCoursesForSlots() {
        try {
            val slots = listOf("Slot A", "Slot B", "Slot C", "Slot D", "Slot E", "Slot F", "Slot G", "Slot H")
            
            slots.forEach { slot ->
                val courses = CsvCourseStore.getCoursesBySlot(this, slot)
                Log.d("SelectSlots", "Slot $slot has ${courses.size} courses")
                
                // Log course details for each slot
                courses.forEach { course ->
                    Log.d("SelectSlots", "  - ${course.courseId}: ${course.courseName} (${course.credits} credits, ${course.seats} seats)")
                }
            }
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error loading courses for slots: ${e.message}")
        }
    }
    
    private fun initializeUI() {
        try {
            // Initialize confirm button as enabled since Slot A is pre-selected
            confirmSelectionButton.isEnabled = true
            confirmSelectionButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.blue)
            
            // Course details container removed as not shown in image
            
            // Set initial header text
            selectSlotsHeader.text = "Select Slots"
            selectPreferredTimeSlot.text = "Select your preferred time slot"
            
            // Pre-select Slot A to match the image
            selectedSlot = "A"
            selectedSlotDetails = slotDetailsMap["A"]
            slotAButton.text = "Selected"
            slotAButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.gray)
            slotAButton.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            
            // Test slot data
            Log.d("SelectSlots", "Slot data count: ${slotDetailsMap.size}")
            slotDetailsMap.forEach { (key, value) ->
                Log.d("SelectSlots", "Slot $key: ${value.subject}")
            }
            
            Log.d("SelectSlots", "UI initialized successfully with Slot A pre-selected")
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error initializing UI: ${e.message}")
        }
    }
    
    private fun confirmSelection() {
        try {
            if (selectedSlot == null || selectedSlotDetails == null) {
                Toast.makeText(this, "Please select a slot first", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Navigate directly to enrollment activity without confirmation dialog
            processSlotSelection()
                
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error confirming selection: ${e.message}")
            Toast.makeText(this, "Error confirming selection", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun processSlotSelection() {
        try {
            if (selectedSlotDetails != null) {
                Log.d("SelectSlots", "Processing slot selection: ${selectedSlotDetails!!.slotName}")
                
                // Get student data from intent
                val studentId = intent.getStringExtra("USER_ID")
                val studentName = intent.getStringExtra("FULL_NAME")
                val registerNumber = intent.getStringExtra("REGISTER_NUMBER")
                val department = intent.getStringExtra("DEPARTMENT")
                val collegeName = intent.getStringExtra("COLLEGE_NAME")
                val program = intent.getStringExtra("PROGRAM")
                val joinYear = intent.getStringExtra("JOIN_YEAR")
                val admissionDate = intent.getStringExtra("ADMISSION_DATE")
                val phone = intent.getStringExtra("PHONE")
                
                // Navigate directly to enrollment activity
                val intent = Intent(this, StdEnrollmentActivity::class.java)
                
                // Pass slot information
                intent.putExtra("selected_slot", selectedSlot)
                intent.putExtra("slot_details", selectedSlotDetails!!.slotName)
                intent.putExtra("slot_time", selectedSlotDetails!!.time)
                intent.putExtra("slot_subject", selectedSlotDetails!!.subject)
                intent.putExtra("slot_professor", selectedSlotDetails!!.professor)
                intent.putExtra("slot_room", selectedSlotDetails!!.room)
                intent.putExtra("slot_available", selectedSlotDetails!!.available)
                
                // Pass student information
                intent.putExtra("USER_ID", studentId)
                intent.putExtra("FULL_NAME", studentName)
                intent.putExtra("REGISTER_NUMBER", registerNumber)
                intent.putExtra("DEPARTMENT", department)
                intent.putExtra("COLLEGE_NAME", collegeName)
                intent.putExtra("PROGRAM", program)
                intent.putExtra("JOIN_YEAR", joinYear)
                intent.putExtra("ADMISSION_DATE", admissionDate)
                intent.putExtra("PHONE", phone)
                
                Log.d("SelectSlots", "Passing student data to enrollment - ID: $studentId, Name: $studentName")
                startActivity(intent)
                // Don't finish here - let user navigate back if needed
            }
        } catch (e: Exception) {
            Log.e("SelectSlots", "Error processing slot selection: ${e.message}")
            Toast.makeText(this, "Error processing selection", Toast.LENGTH_SHORT).show()
        }
    }
    
    // Data class for slot details
    data class SlotDetails(
        val slotName: String,
        val time: String,
        val subject: String,
        val professor: String,
        val room: String,
        val capacity: String,
        val available: String,
        val description: String,
        val courseCode: String,
        val credits: String,
        val courseType: String
    )
}


