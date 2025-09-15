package com.example.unihub.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.Calendar

data class CourseRequest(
    val requestId: String,
    val studentId: String,
    val studentName: String,
    val registerNumber: String,
    val courseId: String,
    val courseCode: String,
    val courseName: String,
    val slotId: String,
    val slotSelection: String,
    val requestDate: String,
    val status: String, // PENDING, APPROVED, REJECTED
    val adminNotes: String = ""
)

data class Course(
    val courseId: String,
    val courseName: String,
    val facultyName: String,
    val credits: Int,
    val seats: Int,
    val courseType: String, // CORE, ELECTIVE
    val slot: String // Slot A, Slot B, etc.
)

object CsvCourseStore {
    private const val COURSES_FILE = "courses.csv"
    private const val REQUESTS_FILE = "course_requests.csv"
    private var courses: MutableMap<String, Course>? = null
    private var requests: MutableList<CourseRequest>? = null

    // Load courses from CSV
    private fun loadCourses(context: Context) {
        if (courses != null) return
        courses = mutableMapOf()
        try {
            context.assets.open(COURSES_FILE).bufferedReader().useLines { lines ->
                lines.drop(1).forEach { line ->
                    val row = parseCsvLine(line)
                    if (row.size >= 7) {
                        val course = Course(
                            courseId = row[0].trim(),
                            courseName = row[1].trim(),
                            facultyName = row[2].trim(),
                            credits = row[3].trim().toIntOrNull() ?: 0,
                            seats = row[4].trim().toIntOrNull() ?: 0,
                            courseType = row[5].trim(),
                            slot = row[6].trim()
                        )
                        courses!![course.courseId] = course
                    }
                }
            }
            Log.d("CsvCourseStore", "Loaded ${courses!!.size} courses from CSV")
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Failed to load courses.csv: ${e.message}")
            courses = mutableMapOf()
        }
    }

    // Load course requests from internal storage
    private fun loadRequests(context: Context) {
        if (requests != null) {
            Log.d("CsvCourseStore", "Requests already loaded: ${requests!!.size}")
            return
        }
        
        Log.d("CsvCourseStore", "=== LOADING COURSE REQUESTS ===")
        requests = mutableListOf()
        
        try {
            val file = File(context.filesDir, REQUESTS_FILE)
            Log.d("CsvCourseStore", "Looking for file: ${file.absolutePath}")
            Log.d("CsvCourseStore", "File exists: ${file.exists()}")
            
            if (file.exists()) {
                Log.d("CsvCourseStore", "File size: ${file.length()} bytes")
                
                val fileContent = file.readText()
                Log.d("CsvCourseStore", "File content:\n$fileContent")
                
                file.bufferedReader().useLines { lines ->
                    val linesList = lines.toList()
                    Log.d("CsvCourseStore", "Total lines in file: ${linesList.size}")
                    
                    linesList.drop(1).forEachIndexed { index, line ->
                        Log.d("CsvCourseStore", "Processing line ${index + 2}: $line")
                        val row = parseCsvLine(line)
                        Log.d("CsvCourseStore", "Parsed row: $row (${row.size} columns)")
                        
                        if (row.size >= 11) {
                            val request = CourseRequest(
                                requestId = row[0].trim(),
                                studentId = row[1].trim(),
                                studentName = row[2].trim(),
                                registerNumber = row[3].trim(),
                                courseId = row[4].trim(),
                                courseCode = row[5].trim(),
                                courseName = row[6].trim(),
                                slotId = row[7].trim(),
                                slotSelection = row[7].trim(),
                                requestDate = row[8].trim(),
                                status = row[9].trim(),
                                adminNotes = if (row.size > 10) row[10].trim() else ""
                            )
                            requests!!.add(request)
                            Log.d("CsvCourseStore", "Added request: $request")
                        } else {
                            Log.w("CsvCourseStore", "Skipping line with insufficient columns: $line")
                        }
                    }
                }
            } else {
                Log.d("CsvCourseStore", "File does not exist, starting with empty list")
            }
            
            Log.d("CsvCourseStore", "Loaded ${requests!!.size} course requests")
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Failed to load course requests: ${e.message}")
            Log.e("CsvCourseStore", "Exception details: ${e.stackTraceToString()}")
            requests = mutableListOf()
        }
    }

    // Save course requests to internal storage
    private fun saveRequests(context: Context): Boolean {
        try {
            Log.d("CsvCourseStore", "=== SAVING COURSE REQUESTS ===")
            Log.d("CsvCourseStore", "Requests to save: ${requests?.size ?: 0}")
            
            val file = File(context.filesDir, REQUESTS_FILE)
            Log.d("CsvCourseStore", "Saving to file: ${file.absolutePath}")
            Log.d("CsvCourseStore", "File exists before write: ${file.exists()}")
            
            file.bufferedWriter().use { writer ->
                // Write header
                val header = "request_id,student_id,student_name,register_number,course_id,course_code,course_name,slot_selection,request_date,status,admin_notes\n"
                writer.write(header)
                Log.d("CsvCourseStore", "Wrote header: $header")
                
                // Write data
                requests?.forEach { request ->
                    val line = "${request.requestId},${request.studentId},${request.studentName},${request.registerNumber},${request.courseId},${request.courseCode},${request.courseName},${request.slotSelection},${request.requestDate},${request.status},${request.adminNotes}\n"
                    writer.write(line)
                    Log.d("CsvCourseStore", "Wrote request line: $line")
                }
            }
            
            Log.d("CsvCourseStore", "File exists after write: ${file.exists()}")
            Log.d("CsvCourseStore", "File size after write: ${file.length()} bytes")
            
            // Verify the file was written correctly
            val fileContent = file.readText()
            Log.d("CsvCourseStore", "File content after write:\n$fileContent")
            
            Log.d("CsvCourseStore", "Successfully saved ${requests?.size ?: 0} course requests")
            return true
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Failed to save course requests: ${e.message}")
            Log.e("CsvCourseStore", "Exception details: ${e.stackTraceToString()}")
            return false
        }
    }

    // Get all available courses
    fun getCourses(context: Context): List<Course> {
        loadCoursesFromFile(context)
        return courses?.values?.toList() ?: emptyList()
    }

    // Get course by ID
    fun getCourse(context: Context, courseId: String): Course? {
        loadCoursesFromFile(context)
        return courses?.get(courseId)
    }
    
    // Get courses by slot
    fun getCoursesBySlot(context: Context, slot: String): List<Course> {
        loadCoursesFromFile(context)
        return courses?.values?.filter { it.slot.equals(slot, ignoreCase = true) } ?: emptyList()
    }
    
    // Get approved courses for a student
    fun getApprovedCoursesForStudent(context: Context, studentId: String): List<Course> {
        loadRequests(context)
        val approvedRequests = requests?.filter { 
            it.studentId == studentId && it.status == "APPROVED" 
        } ?: emptyList()
        
        return approvedRequests.mapNotNull { request ->
            getCourse(context, request.courseId)
        }
    }

    // Submit course request
    fun submitCourseRequest(
        context: Context,
        studentId: String,
        studentName: String,
        registerNumber: String,
        courseId: String,
        courseName: String,
        slotSelection: String
    ): Boolean {
        Log.d("CsvCourseStore", "=== SUBMITTING COURSE REQUEST ===")
        Log.d("CsvCourseStore", "Student ID: $studentId")
        Log.d("CsvCourseStore", "Student Name: $studentName")
        Log.d("CsvCourseStore", "Register Number: $registerNumber")
        Log.d("CsvCourseStore", "Course ID: $courseId")
        Log.d("CsvCourseStore", "Course Name: $courseName")
        Log.d("CsvCourseStore", "Slot Selection: $slotSelection")
        
        loadRequests(context)
        Log.d("CsvCourseStore", "Current requests count before adding: ${requests?.size ?: 0}")
        
        val course = getCourse(context, courseId)
        if (course == null) {
            Log.e("CsvCourseStore", "Course not found: $courseId")
            return false
        }
        
        if (course.seats <= 0) {
            Log.e("CsvCourseStore", "Course has no available seats: $courseId (${course.seats})")
            return false
        }
        
        Log.d("CsvCourseStore", "Course found: ${course.courseName} (${course.seats} seats available)")

        val requestId = UUID.randomUUID().toString()
        val requestDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        
        Log.d("CsvCourseStore", "Generated Request ID: $requestId")
        Log.d("CsvCourseStore", "Request Date: $requestDate")
        
        val request = CourseRequest(
            requestId = requestId,
            studentId = studentId,
            studentName = studentName,
            registerNumber = registerNumber,
            courseId = courseId,
            courseCode = courseId, // Using courseId as courseCode for now
            courseName = courseName,
            slotId = course.slot, // Use the course's assigned slot
            slotSelection = slotSelection,
            requestDate = requestDate,
            status = "PENDING"
        )

        Log.d("CsvCourseStore", "Created request object: $request")
        
        if (requests == null) {
            Log.e("CsvCourseStore", "Requests list is null! Initializing...")
            requests = mutableListOf()
        }
        
        requests?.add(request)
        Log.d("CsvCourseStore", "Added request to list. New count: ${requests?.size ?: 0}")
        
        val saveResult = saveRequests(context)
        Log.d("CsvCourseStore", "Save result: $saveResult")
        
        Log.d("CsvCourseStore", "=== COURSE REQUEST SUBMISSION COMPLETE ===")
        return true
    }

    // Get requests for a student
    fun getStudentRequests(context: Context, studentId: String): List<CourseRequest> {
        loadRequests(context)
        return requests?.filter { it.studentId == studentId } ?: emptyList()
    }

    // Get all pending requests (for admin)
    fun getAllRequests(context: Context): List<CourseRequest> {
        loadRequests(context)
        return requests ?: emptyList()
    }
    
    // Debug method to check CSV file contents
    fun debugCsvFile(context: Context) {
        try {
            val file = File(context.filesDir, REQUESTS_FILE)
            Log.d("CsvCourseStore", "=== DEBUG CSV FILE ===")
            Log.d("CsvCourseStore", "File path: ${file.absolutePath}")
            Log.d("CsvCourseStore", "File exists: ${file.exists()}")
            Log.d("CsvCourseStore", "File size: ${file.length()} bytes")
            
            if (file.exists()) {
                val content = file.readText()
                Log.d("CsvCourseStore", "File content:\n$content")
            } else {
                Log.d("CsvCourseStore", "File does not exist")
            }
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Error reading CSV file: ${e.message}")
        }
    }
    
    // Add new course to CSV file
    fun addCourseToCsv(
        context: Context,
        courseId: String,
        courseName: String,
        facultyName: String,
        credits: Int,
        seats: Int,
        courseType: String,
        slot: String
    ): Boolean {
        try {
            Log.d("CsvCourseStore", "=== ADDING NEW COURSE ===")
            Log.d("CsvCourseStore", "Course ID: $courseId")
            Log.d("CsvCourseStore", "Course Name: $courseName")
            Log.d("CsvCourseStore", "Faculty Name: $facultyName")
            Log.d("CsvCourseStore", "Credits: $credits")
            Log.d("CsvCourseStore", "Seats: $seats")
            Log.d("CsvCourseStore", "Course Type: $courseType")
            Log.d("CsvCourseStore", "Slot: $slot")
            
            // Load current courses
            loadCoursesFromFile(context)
            
            // Check if course already exists
            if (courses?.containsKey(courseId) == true) {
                Log.e("CsvCourseStore", "Course already exists: $courseId")
                return false
            }
            
            // Create new course
            val newCourse = Course(
                courseId = courseId,
                courseName = courseName,
                facultyName = facultyName,
                credits = credits,
                seats = seats,
                courseType = courseType,
                slot = slot
            )
            
            // Add to courses map
            courses?.set(courseId, newCourse)
            
            // Save to CSV file
            val success = saveCoursesToCsv(context)
            
            if (success) {
                Log.d("CsvCourseStore", "Course added successfully: $courseId")
            } else {
                Log.e("CsvCourseStore", "Failed to save course to CSV: $courseId")
            }
            
            return success
            
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Error adding course: ${e.message}")
            Log.e("CsvCourseStore", "Exception details: ${e.stackTraceToString()}")
            return false
        }
    }
    
    // Save courses to CSV file
    private fun saveCoursesToCsv(context: Context): Boolean {
        try {
            Log.d("CsvCourseStore", "=== SAVING COURSES TO CSV ===")
            Log.d("CsvCourseStore", "Courses to save: ${courses?.size ?: 0}")
            
            val file = File(context.filesDir, "courses_updated.csv")
            Log.d("CsvCourseStore", "Saving to file: ${file.absolutePath}")
            
            file.bufferedWriter().use { writer ->
                // Write header
                val header = "course_id,course_name,faculty_name,credits,seats,course_type,slot\n"
                writer.write(header)
                Log.d("CsvCourseStore", "Wrote header: $header")
                
                // Write data
                courses?.values?.forEach { course ->
                    val line = "${course.courseId},${course.courseName},${course.facultyName},${course.credits},${course.seats},${course.courseType},${course.slot}\n"
                    writer.write(line)
                    Log.d("CsvCourseStore", "Wrote course line: $line")
                }
            }
            
            Log.d("CsvCourseStore", "File exists after write: ${file.exists()}")
            Log.d("CsvCourseStore", "File size after write: ${file.length()} bytes")
            
            // Verify the file was written correctly
            val fileContent = file.readText()
            Log.d("CsvCourseStore", "File content after write:\n$fileContent")
            
            Log.d("CsvCourseStore", "Successfully saved ${courses?.size ?: 0} courses to CSV")
            return true
            
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Failed to save courses to CSV: ${e.message}")
            Log.e("CsvCourseStore", "Exception details: ${e.stackTraceToString()}")
            return false
        }
    }
    
    // Debug method to check courses CSV file contents
    fun debugCoursesCsvFile(context: Context) {
        try {
            val file = File(context.filesDir, "courses_updated.csv")
            Log.d("CsvCourseStore", "=== DEBUG COURSES CSV FILE ===")
            Log.d("CsvCourseStore", "File path: ${file.absolutePath}")
            Log.d("CsvCourseStore", "File exists: ${file.exists()}")
            Log.d("CsvCourseStore", "File size: ${file.length()} bytes")
            
            if (file.exists()) {
                val content = file.readText()
                Log.d("CsvCourseStore", "File content:\n$content")
            } else {
                Log.d("CsvCourseStore", "File does not exist")
            }
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Error reading courses CSV file: ${e.message}")
        }
    }

    // Update request status (admin function)
    fun updateRequestStatus(
        context: Context,
        requestId: String,
        status: String,
        adminNotes: String = ""
    ): Boolean {
        loadRequests(context)
        
        val requestIndex = requests?.indexOfFirst { it.requestId == requestId } ?: -1
        if (requestIndex == -1) return false

        val request = requests!![requestIndex]
        val updatedRequest = request.copy(status = status, adminNotes = adminNotes)
        requests!![requestIndex] = updatedRequest
        
        saveRequests(context)
        
        // If approved, mark course as in progress in credits
        if (status == "APPROVED") {
            val course = getCourse(context, request.courseId)
            if (course != null) {
                val currentSemester = getCurrentSemester()
                val currentYear = getCurrentAcademicYear()
                
                CsvCreditsStore.markCourseInProgress(
                    context = context,
                    studentId = request.studentId,
                    courseId = request.courseId,
                    courseName = request.courseName,
                    credits = course.credits,
                    semester = currentSemester,
                    academicYear = currentYear
                )
                
                Log.d("CsvCourseStore", "Course marked as in progress: ${request.courseId}")
            }
        }
        
        Log.d("CsvCourseStore", "Request status updated: $requestId -> $status")
        return true
    }
    
    private fun getCurrentSemester(): String {
        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH) + 1 // Calendar months are 0-based
        return when (month) {
            in 1..5 -> "Spring"
            in 6..8 -> "Summer"
            in 9..12 -> "Fall"
            else -> "Fall"
        }
    }
    
    private fun getCurrentAcademicYear(): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        
        return if (month >= 9) {
            "$year-${year + 1}"
        } else {
            "${year - 1}-$year"
        }
    }

    // Update course availability
    fun updateCourseAvailability(
        context: Context,
        courseId: String,
        newSeats: Int
    ): Boolean {
        loadCoursesFromFile(context)
        val course = courses?.get(courseId) ?: return false
        
        val updatedCourse = course.copy(seats = newSeats)
        courses!![courseId] = updatedCourse
        
        Log.d("CsvCourseStore", "Course availability updated: $courseId -> $newSeats")
        return true
    }
    
    // Load courses from internal storage first, then assets
    private fun loadCoursesFromFile(context: Context) {
        if (courses != null) return
        courses = mutableMapOf()
        
        // Try to load from internal storage first
        try {
            val internalFile = File(context.filesDir, "courses_updated.csv")
            if (internalFile.exists()) {
                Log.d("CsvCourseStore", "Loading courses from internal storage: ${internalFile.absolutePath}")
                loadCoursesFromFile(context, internalFile)
                return
            } else {
                Log.d("CsvCourseStore", "Internal courses file not found, creating from assets")
                // Create internal file from assets
                createInternalCoursesFile(context)
                if (internalFile.exists()) {
                    loadCoursesFromFile(context, internalFile)
                    return
                }
            }
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Failed to load from internal storage: ${e.message}")
        }
        
        // Fallback to assets
        Log.d("CsvCourseStore", "Falling back to assets file")
        loadCourses(context)
    }
    
    // Create internal courses file from assets
    private fun createInternalCoursesFile(context: Context) {
        try {
            val internalFile = File(context.filesDir, "courses_updated.csv")
            val assetsFile = context.assets.open(COURSES_FILE)
            
            internalFile.bufferedWriter().use { writer ->
                assetsFile.bufferedReader().use { reader ->
                    reader.copyTo(writer)
                }
            }
            
            Log.d("CsvCourseStore", "Created internal courses file from assets")
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Failed to create internal courses file: ${e.message}")
        }
    }
    
    // Load courses from a specific file
    private fun loadCoursesFromFile(context: Context, file: File) {
        try {
            file.bufferedReader().useLines { lines ->
                lines.drop(1).forEach { line ->
                    val row = parseCsvLine(line)
                    if (row.size >= 7) {
                        val course = Course(
                            courseId = row[0].trim(),
                            courseName = row[1].trim(),
                            facultyName = row[2].trim(),
                            credits = row[3].trim().toIntOrNull() ?: 0,
                            seats = row[4].trim().toIntOrNull() ?: 0,
                            courseType = row[5].trim(),
                            slot = row[6].trim()
                        )
                        courses!![course.courseId] = course
                    }
                }
            }
            Log.d("CsvCourseStore", "Loaded ${courses!!.size} courses from file")
        } catch (e: Exception) {
            Log.e("CsvCourseStore", "Failed to load courses from file: ${e.message}")
            courses = mutableMapOf()
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        line.forEach { ch ->
            when (ch) {
                '"' -> {
                    inQuotes = !inQuotes
                }
                ',' -> {
                    if (inQuotes) sb.append(ch) else {
                        result.add(sb.toString())
                        sb.setLength(0)
                    }
                }
                else -> sb.append(ch)
            }
        }
        result.add(sb.toString())
        return result
    }
}
