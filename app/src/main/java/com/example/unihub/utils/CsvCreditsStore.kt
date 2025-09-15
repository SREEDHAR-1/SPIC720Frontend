package com.example.unihub.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class CreditRecord(
    val studentId: String,
    val courseId: String,
    val courseName: String,
    val creditsEarned: Int,
    val grade: String,
    val semester: String,
    val academicYear: String,
    val status: String // COMPLETED, IN_PROGRESS, FAILED
)

data class CreditSummary(
    val totalCreditsEarned: Int,
    val totalCreditsAttempted: Int,
    val gpa: Double,
    val completedCourses: Int,
    val inProgressCourses: Int,
    val failedCourses: Int
)

object CsvCreditsStore {
    private const val CREDITS_FILE = "credits.csv"
    private var creditRecords: MutableList<CreditRecord>? = null
    
    private fun ensureLoaded(context: Context) {
        if (creditRecords != null) return
        creditRecords = mutableListOf()
        
        try {
            val file = File(context.filesDir, CREDITS_FILE)
            if (file.exists()) {
                file.bufferedReader().useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val parts = line.split(",")
                        if (parts.size >= 8) {
                            creditRecords?.add(
                                CreditRecord(
                                    studentId = parts[0],
                                    courseId = parts[1],
                                    courseName = parts[2],
                                    creditsEarned = parts[3].toIntOrNull() ?: 0,
                                    grade = parts[4],
                                    semester = parts[5],
                                    academicYear = parts[6],
                                    status = parts[7]
                                )
                            )
                        }
                    }
                }
            } else {
                // Load from assets if file doesn't exist
                context.assets.open(CREDITS_FILE).bufferedReader().useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val parts = line.split(",")
                        if (parts.size >= 8) {
                            creditRecords?.add(
                                CreditRecord(
                                    studentId = parts[0],
                                    courseId = parts[1],
                                    courseName = parts[2],
                                    creditsEarned = parts[3].toIntOrNull() ?: 0,
                                    grade = parts[4],
                                    semester = parts[5],
                                    academicYear = parts[6],
                                    status = parts[7]
                                )
                            )
                        }
                    }
                }
            }
            Log.d("CsvCreditsStore", "Loaded ${creditRecords?.size} credit records")
        } catch (e: Exception) {
            Log.e("CsvCreditsStore", "Error loading credit records", e)
        }
    }
    
    private fun saveCredits(context: Context) {
        try {
            val file = File(context.filesDir, CREDITS_FILE)
            file.bufferedWriter().use { writer ->
                writer.write("student_id,course_code,course_name,credits_earned,grade,semester,academic_year,status\n")
                creditRecords?.forEach { record ->
                    writer.write("${record.studentId},${record.courseId},${record.courseName},${record.creditsEarned},${record.grade},${record.semester},${record.academicYear},${record.status}\n")
                }
            }
        } catch (e: Exception) {
            Log.e("CsvCreditsStore", "Error saving credit records", e)
        }
    }
    
    fun addCreditRecord(
        context: Context,
        studentId: String,
        courseId: String,
        courseName: String,
        creditsEarned: Int,
        grade: String,
        semester: String,
        academicYear: String,
        status: String
    ): Boolean {
        try {
            ensureLoaded(context)
            
            val record = CreditRecord(
                studentId = studentId,
                courseId = courseId,
                courseName = courseName,
                creditsEarned = creditsEarned,
                grade = grade,
                semester = semester,
                academicYear = academicYear,
                status = status
            )
            
            creditRecords?.add(record)
            saveCredits(context)
            
            Log.d("CsvCreditsStore", "Credit record added: $courseId")
            return true
        } catch (e: Exception) {
            Log.e("CsvCreditsStore", "Error adding credit record", e)
            return false
        }
    }
    
    fun getStudentCredits(context: Context, studentId: String): List<CreditRecord> {
        ensureLoaded(context)
        return creditRecords?.filter { it.studentId == studentId } ?: emptyList()
    }
    
    fun getCreditSummary(context: Context, studentId: String): CreditSummary {
        val records = getStudentCredits(context, studentId)
        
        val totalCreditsEarned = records.filter { it.status == "COMPLETED" }.sumOf { it.creditsEarned }
        val totalCreditsAttempted = records.sumOf { it.creditsEarned }
        val completedCourses = records.count { it.status == "COMPLETED" }
        val inProgressCourses = records.count { it.status == "IN_PROGRESS" }
        val failedCourses = records.count { it.status == "FAILED" }
        
        // Calculate GPA (simplified - you can enhance this)
        val gradePoints = records.filter { it.status == "COMPLETED" }.sumOf { record ->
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
        
        val gpa = if (totalCreditsEarned > 0) gradePoints / totalCreditsEarned else 0.0
        
        return CreditSummary(
            totalCreditsEarned = totalCreditsEarned,
            totalCreditsAttempted = totalCreditsAttempted,
            gpa = gpa,
            completedCourses = completedCourses,
            inProgressCourses = inProgressCourses,
            failedCourses = failedCourses
        )
    }
    
    fun getCreditsBySemester(context: Context, studentId: String, semester: String): List<CreditRecord> {
        return getStudentCredits(context, studentId).filter { it.semester == semester }
    }
    
    fun getCreditsByAcademicYear(context: Context, studentId: String, academicYear: String): List<CreditRecord> {
        return getStudentCredits(context, studentId).filter { it.academicYear == academicYear }
    }
    
    fun updateCourseCompletion(
        context: Context,
        studentId: String,
        courseId: String,
        courseName: String,
        credits: Int,
        grade: String,
        semester: String,
        academicYear: String
    ): Boolean {
        try {
            ensureLoaded(context)
            
            // Check if record already exists
            val existingRecordIndex = creditRecords?.indexOfFirst { 
                it.studentId == studentId && it.courseId == courseId 
            } ?: -1
            
            val record = CreditRecord(
                studentId = studentId,
                courseId = courseId,
                courseName = courseName,
                creditsEarned = credits,
                grade = grade,
                semester = semester,
                academicYear = academicYear,
                status = if (grade == "F") "FAILED" else "COMPLETED"
            )
            
            if (existingRecordIndex >= 0) {
                // Update existing record
                creditRecords!![existingRecordIndex] = record
            } else {
                // Add new record
                creditRecords?.add(record)
            }
            
            saveCredits(context)
            Log.d("CsvCreditsStore", "Course completion updated: $courseId - $grade")
            return true
        } catch (e: Exception) {
            Log.e("CsvCreditsStore", "Error updating course completion", e)
            return false
        }
    }
    
    fun markCourseInProgress(
        context: Context,
        studentId: String,
        courseId: String,
        courseName: String,
        credits: Int,
        semester: String,
        academicYear: String
    ): Boolean {
        try {
            ensureLoaded(context)
            
            // Check if record already exists
            val existingRecordIndex = creditRecords?.indexOfFirst { 
                it.studentId == studentId && it.courseId == courseId 
            } ?: -1
            
            val record = CreditRecord(
                studentId = studentId,
                courseId = courseId,
                courseName = courseName,
                creditsEarned = credits,
                grade = "IN_PROGRESS",
                semester = semester,
                academicYear = academicYear,
                status = "IN_PROGRESS"
            )
            
            if (existingRecordIndex >= 0) {
                // Update existing record
                creditRecords!![existingRecordIndex] = record
            } else {
                // Add new record
                creditRecords?.add(record)
            }
            
            saveCredits(context)
            Log.d("CsvCreditsStore", "Course marked as in progress: $courseId")
            return true
        } catch (e: Exception) {
            Log.e("CsvCreditsStore", "Error marking course as in progress", e)
            return false
        }
    }
}
