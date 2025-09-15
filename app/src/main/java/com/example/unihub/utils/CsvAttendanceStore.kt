package com.example.unihub.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class AttendanceRecord(
    val recordId: String,
    val studentId: String,
    val studentName: String,
    val courseId: String,
    val courseName: String,
    val date: String,
    val status: String, // PRESENT, ABSENT, LATE
    val timeIn: String = "",
    val timeOut: String = "",
    val notes: String = ""
)

data class CourseAttendance(
    val courseId: String,
    val courseName: String,
    val totalClasses: Int,
    val presentClasses: Int,
    val absentClasses: Int,
    val lateClasses: Int,
    val attendancePercentage: Double
)

object CsvAttendanceStore {
    private const val ATTENDANCE_FILE = "attendance_records.csv"
    private const val COURSE_ATTENDANCE_FILE = "course_attendance.csv"
    
    private var attendanceRecords: MutableList<AttendanceRecord>? = null
    private var courseAttendance: MutableMap<String, CourseAttendance>? = null
    
    private fun ensureAttendanceLoaded(context: Context) {
        if (attendanceRecords != null) return
        attendanceRecords = mutableListOf()
        
        try {
            val file = File(context.filesDir, ATTENDANCE_FILE)
            if (file.exists()) {
                file.bufferedReader().useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val parts = line.split(",")
                        if (parts.size >= 7) {
                            attendanceRecords?.add(
                                AttendanceRecord(
                                    recordId = parts[0],
                                    studentId = parts[1],
                                    studentName = parts[2],
                                    courseId = parts[3],
                                    courseName = parts[4],
                                    date = parts[5],
                                    status = parts[6],
                                    timeIn = parts.getOrNull(7) ?: "",
                                    timeOut = parts.getOrNull(8) ?: "",
                                    notes = parts.getOrNull(9) ?: ""
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("CsvAttendanceStore", "Error loading attendance records", e)
        }
    }
    
    private fun ensureCourseAttendanceLoaded(context: Context) {
        if (courseAttendance != null) return
        courseAttendance = mutableMapOf()
        
        try {
            val file = File(context.filesDir, COURSE_ATTENDANCE_FILE)
            if (file.exists()) {
                file.bufferedReader().useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val parts = line.split(",")
                        if (parts.size >= 7) {
                            courseAttendance?.put(parts[0], CourseAttendance(
                                courseId = parts[0],
                                courseName = parts[1],
                                totalClasses = parts[2].toIntOrNull() ?: 0,
                                presentClasses = parts[3].toIntOrNull() ?: 0,
                                absentClasses = parts[4].toIntOrNull() ?: 0,
                                lateClasses = parts[5].toIntOrNull() ?: 0,
                                attendancePercentage = parts[6].toDoubleOrNull() ?: 0.0
                            ))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("CsvAttendanceStore", "Error loading course attendance", e)
        }
    }
    
    private fun saveAttendanceRecords(context: Context) {
        try {
            val file = File(context.filesDir, ATTENDANCE_FILE)
            file.bufferedWriter().use { writer ->
                writer.write("record_id,student_id,student_name,course_code,course_name,date,status,time_in,time_out,notes\n")
                attendanceRecords?.forEach { record ->
                    writer.write("${record.recordId},${record.studentId},${record.studentName},${record.courseId},${record.courseName},${record.date},${record.status},${record.timeIn},${record.timeOut},${record.notes}\n")
                }
            }
        } catch (e: Exception) {
            Log.e("CsvAttendanceStore", "Error saving attendance records", e)
        }
    }
    
    private fun saveCourseAttendance(context: Context) {
        try {
            val file = File(context.filesDir, COURSE_ATTENDANCE_FILE)
            file.bufferedWriter().use { writer ->
                writer.write("course_code,course_name,total_classes,present_classes,absent_classes,late_classes,attendance_percentage\n")
                courseAttendance?.values?.forEach { course ->
                    writer.write("${course.courseId},${course.courseName},${course.totalClasses},${course.presentClasses},${course.absentClasses},${course.lateClasses},${course.attendancePercentage}\n")
                }
            }
        } catch (e: Exception) {
            Log.e("CsvAttendanceStore", "Error saving course attendance", e)
        }
    }
    
    fun markAttendance(
        context: Context,
        studentId: String,
        studentName: String,
        courseId: String,
        courseName: String,
        status: String,
        timeIn: String = "",
        timeOut: String = "",
        notes: String = ""
    ): Boolean {
        try {
            ensureAttendanceLoaded(context)
            
            val recordId = "ATT_${System.currentTimeMillis()}"
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            
            val record = AttendanceRecord(
                recordId = recordId,
                studentId = studentId,
                studentName = studentName,
                courseId = courseId,
                courseName = courseName,
                date = date,
                status = status,
                timeIn = timeIn,
                timeOut = timeOut,
                notes = notes
            )
            
            attendanceRecords?.add(record)
            saveAttendanceRecords(context)
            
            // Update course attendance summary
            updateCourseAttendance(context, courseId, courseName, status)
            
            Log.d("CsvAttendanceStore", "Attendance marked: $recordId")
            return true
        } catch (e: Exception) {
            Log.e("CsvAttendanceStore", "Error marking attendance", e)
            return false
        }
    }
    
    private fun updateCourseAttendance(context: Context, courseId: String, courseName: String, status: String) {
        ensureCourseAttendanceLoaded(context)
        
        val course = courseAttendance?.get(courseId) ?: CourseAttendance(
            courseId = courseId,
            courseName = courseName,
            totalClasses = 0,
            presentClasses = 0,
            absentClasses = 0,
            lateClasses = 0,
            attendancePercentage = 0.0
        )
        
        val updatedCourse = when (status) {
            "PRESENT" -> course.copy(
                totalClasses = course.totalClasses + 1,
                presentClasses = course.presentClasses + 1
            )
            "ABSENT" -> course.copy(
                totalClasses = course.totalClasses + 1,
                absentClasses = course.absentClasses + 1
            )
            "LATE" -> course.copy(
                totalClasses = course.totalClasses + 1,
                lateClasses = course.lateClasses + 1
            )
            else -> course
        }
        
        val attendancePercentage = if (updatedCourse.totalClasses > 0) {
            ((updatedCourse.presentClasses + updatedCourse.lateClasses) * 100.0) / updatedCourse.totalClasses
        } else 0.0
        
        courseAttendance?.put(courseId, updatedCourse.copy(attendancePercentage = attendancePercentage))
        saveCourseAttendance(context)
    }
    
    fun getStudentAttendance(context: Context, studentId: String): List<AttendanceRecord> {
        ensureAttendanceLoaded(context)
        return attendanceRecords?.filter { it.studentId == studentId } ?: emptyList()
    }
    
    fun getCourseAttendance(context: Context, courseId: String): CourseAttendance? {
        ensureCourseAttendanceLoaded(context)
        return courseAttendance?.get(courseId)
    }
    
    fun getAllCourseAttendance(context: Context): List<CourseAttendance> {
        ensureCourseAttendanceLoaded(context)
        return courseAttendance?.values?.toList() ?: emptyList()
    }
    
    fun getAttendanceByDate(context: Context, studentId: String, date: String): List<AttendanceRecord> {
        ensureAttendanceLoaded(context)
        return attendanceRecords?.filter { 
            it.studentId == studentId && it.date == date 
        } ?: emptyList()
    }
    
    fun getAttendanceByDateRange(context: Context, studentId: String, startDate: String, endDate: String): List<AttendanceRecord> {
        ensureAttendanceLoaded(context)
        return attendanceRecords?.filter { 
            it.studentId == studentId && it.date >= startDate && it.date <= endDate 
        } ?: emptyList()
    }
    
    fun getAttendanceByCourse(context: Context, studentId: String, courseId: String): List<AttendanceRecord> {
        ensureAttendanceLoaded(context)
        return attendanceRecords?.filter { 
            it.studentId == studentId && it.courseId == courseId 
        } ?: emptyList()
    }
    
    fun getAttendanceSummary(context: Context, studentId: String): Map<String, Any> {
        val records = getStudentAttendance(context, studentId)
        val totalClasses = records.size
        val presentClasses = records.count { it.status == "PRESENT" }
        val absentClasses = records.count { it.status == "ABSENT" }
        val lateClasses = records.count { it.status == "LATE" }
        val attendancePercentage = if (totalClasses > 0) {
            ((presentClasses + lateClasses) * 100.0) / totalClasses
        } else 0.0
        
        return mapOf(
            "totalClasses" to totalClasses,
            "presentClasses" to presentClasses,
            "absentClasses" to absentClasses,
            "lateClasses" to lateClasses,
            "attendancePercentage" to attendancePercentage
        )
    }
}
