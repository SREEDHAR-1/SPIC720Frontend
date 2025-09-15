package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.unihub.utils.CsvCourseStore

class StdDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stddashboard)

        // Update dashboard with user info and request status
        updateUserInfo()
        updateRequestStatus()

        // Cards grid navigation
        findViewById<LinearLayout?>(R.id.cardMyCourses)?.setOnClickListener {
            val intent = Intent(this, EnrollmentStatusActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.cardAttendance)?.setOnClickListener {
            val intent = Intent(this, AttendancePageActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.cardCredits)?.setOnClickListener {
            val intent = Intent(this, CreditsActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.cardCgpa)?.setOnClickListener {
            val intent = Intent(this, CourseProgressActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.cardAssignment)?.setOnClickListener {
            val intent = Intent(this, AssignmentPageActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.cardTodaysAttendance)?.setOnClickListener {
            val intent = Intent(this, AttendancePageActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        
        // Profile photo click navigation
        findViewById<ImageView?>(R.id.ivProfile)?.setOnClickListener {
            val intent = Intent(this, StdProfileAcitivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        
        // Admin functionality - show on long press of dashboard title
        findViewById<TextView?>(R.id.tvDashboardTitle)?.setOnLongClickListener {
            val adminRequestsButton = findViewById<LinearLayout?>(R.id.rowAdminRequests)
            val adminCompletionButton = findViewById<LinearLayout?>(R.id.rowAdminCompletion)
            if (adminRequestsButton?.visibility == View.GONE) {
                adminRequestsButton.visibility = View.VISIBLE
                adminCompletionButton?.visibility = View.VISIBLE
                Toast.makeText(this, "Admin mode activated - Course Requests & Completion", Toast.LENGTH_LONG).show()
            } else {
                adminRequestsButton?.visibility = View.GONE
                adminCompletionButton?.visibility = View.GONE
                Toast.makeText(this, "Admin mode deactivated", Toast.LENGTH_SHORT).show()
            }
            true
        }
        
        // Admin functionality removed - activities deleted
        findViewById<LinearLayout?>(R.id.rowProfile)?.setOnLongClickListener {
            Toast.makeText(this, "Admin functionality not available", Toast.LENGTH_SHORT).show()
            true
        }
        
        // Debug functionality removed - activity deleted
        findViewById<LinearLayout?>(R.id.rowAttendance)?.setOnLongClickListener {
            Toast.makeText(this, "Debug functionality not available", Toast.LENGTH_SHORT).show()
            true
        }
        
        // Admin functionality removed - activity deleted
        findViewById<LinearLayout?>(R.id.cardCredits)?.setOnLongClickListener {
            Toast.makeText(this, "Admin functionality not available", Toast.LENGTH_SHORT).show()
            true
        }
        
        // Admin functionality removed - activity deleted
        findViewById<LinearLayout?>(R.id.rowAdminRequests)?.setOnClickListener {
            Toast.makeText(this, "Admin functionality not available", Toast.LENGTH_SHORT).show()
        }

        // Admin functionality removed - activity deleted
        findViewById<LinearLayout?>(R.id.rowAdminCompletion)?.setOnClickListener {
            Toast.makeText(this, "Admin functionality not available", Toast.LENGTH_SHORT).show()
        }

        // Details list navigation
        findViewById<LinearLayout?>(R.id.rowCourses)?.setOnClickListener {
            val intent = Intent(this, SelectSlotsActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.rowAttendance)?.setOnClickListener {
            val intent = Intent(this, AttendancePageActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.rowCreditsProgress)?.setOnClickListener {
            val intent = Intent(this, CreditsActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.rowAssignment)?.setOnClickListener {
            val intent = Intent(this, AssignmentPageActivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
        findViewById<LinearLayout?>(R.id.rowProfile)?.setOnClickListener {
            val intent = Intent(this, StdProfileAcitivity::class.java)
            passUserData(intent)
            startActivity(intent)
        }
    }

    private fun updateUserInfo() {
        val fullName = intent.getStringExtra("FULL_NAME")
        val registerNumber = intent.getStringExtra("REGISTER_NUMBER")
        
        if (fullName != null) {
            findViewById<TextView?>(R.id.tvProfileName)?.text = fullName
        }
        if (registerNumber != null) {
            findViewById<TextView?>(R.id.tvProfileRoll)?.text = registerNumber
        }
    }

    private fun updateRequestStatus() {
        val studentId = intent.getStringExtra("USER_ID") ?: return
        val requests = CsvCourseStore.getStudentRequests(this, studentId)
        
        val pendingCount = requests.count { it.status == "PENDING" }
        val approvedCount = requests.count { it.status == "APPROVED" }
        
        // Update My Courses card to show request status
        val myCoursesCard = findViewById<LinearLayout?>(R.id.cardMyCourses)
        if (myCoursesCard != null && (pendingCount > 0 || approvedCount > 0)) {
            val statusText = when {
                pendingCount > 0 -> "Pending: $pendingCount\nApproved: $approvedCount"
                approvedCount > 0 -> "Approved: $approvedCount"
                else -> "No requests"
            }
            
            // Log the status since the TextView doesn't exist in the layout
            Log.d("StdDashboard", "Course request status: $statusText")
        }
    }
    
    private fun passUserData(intent: Intent) {
        // Pass all user data from the current intent to the target activity
        intent.putExtra("USER_ID", this.intent.getStringExtra("USER_ID"))
        intent.putExtra("FULL_NAME", this.intent.getStringExtra("FULL_NAME"))
        intent.putExtra("REGISTER_NUMBER", this.intent.getStringExtra("REGISTER_NUMBER"))
        intent.putExtra("DEPARTMENT", this.intent.getStringExtra("DEPARTMENT"))
        intent.putExtra("COLLEGE_NAME", this.intent.getStringExtra("COLLEGE_NAME"))
        intent.putExtra("PROGRAM", this.intent.getStringExtra("PROGRAM"))
        intent.putExtra("JOIN_YEAR", this.intent.getStringExtra("JOIN_YEAR"))
        intent.putExtra("ADMISSION_DATE", this.intent.getStringExtra("ADMISSION_DATE"))
        intent.putExtra("PHONE", this.intent.getStringExtra("PHONE"))
    }
}
