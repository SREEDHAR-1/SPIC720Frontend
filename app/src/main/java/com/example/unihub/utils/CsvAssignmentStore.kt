package com.example.unihub.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class Assignment(
    val assignmentId: String,
    val studentId: String,
    val courseCode: String,
    val courseName: String,
    val assignmentTitle: String,
    val description: String,
    val dueDate: String,
    val submissionDate: String,
    val status: String, // PENDING, SUBMITTED, GRADED, LATE
    val grade: String,
    val feedback: String,
    val pointsPossible: Int,
    val pointsEarned: Int
)

object CsvAssignmentStore {
    private const val ASSIGNMENTS_FILE = "assignments.csv"
    private var assignments: MutableList<Assignment>? = null
    
    private fun ensureLoaded(context: Context) {
        if (assignments != null) return
        assignments = mutableListOf()
        
        try {
            val file = File(context.filesDir, ASSIGNMENTS_FILE)
            if (file.exists()) {
                file.bufferedReader().useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val parts = line.split(",")
                        if (parts.size >= 13) {
                            assignments?.add(
                                Assignment(
                                    assignmentId = parts[0],
                                    studentId = parts[1],
                                    courseCode = parts[2],
                                    courseName = parts[3],
                                    assignmentTitle = parts[4],
                                    description = parts[5],
                                    dueDate = parts[6],
                                    submissionDate = parts[7],
                                    status = parts[8],
                                    grade = parts[9],
                                    feedback = parts[10],
                                    pointsPossible = parts[11].toIntOrNull() ?: 0,
                                    pointsEarned = parts[12].toIntOrNull() ?: 0
                                )
                            )
                        }
                    }
                }
            } else {
                // Load from assets if file doesn't exist
                context.assets.open(ASSIGNMENTS_FILE).bufferedReader().useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val parts = line.split(",")
                        if (parts.size >= 13) {
                            assignments?.add(
                                Assignment(
                                    assignmentId = parts[0],
                                    studentId = parts[1],
                                    courseCode = parts[2],
                                    courseName = parts[3],
                                    assignmentTitle = parts[4],
                                    description = parts[5],
                                    dueDate = parts[6],
                                    submissionDate = parts[7],
                                    status = parts[8],
                                    grade = parts[9],
                                    feedback = parts[10],
                                    pointsPossible = parts[11].toIntOrNull() ?: 0,
                                    pointsEarned = parts[12].toIntOrNull() ?: 0
                                )
                            )
                        }
                    }
                }
            }
            Log.d("CsvAssignmentStore", "Loaded ${assignments?.size} assignments")
        } catch (e: Exception) {
            Log.e("CsvAssignmentStore", "Error loading assignments", e)
        }
    }
    
    private fun saveAssignments(context: Context) {
        try {
            val file = File(context.filesDir, ASSIGNMENTS_FILE)
            file.bufferedWriter().use { writer ->
                writer.write("assignment_id,student_id,course_code,course_name,assignment_title,description,due_date,submission_date,status,grade,feedback,points_possible,points_earned\n")
                assignments?.forEach { assignment ->
                    writer.write("${assignment.assignmentId},${assignment.studentId},${assignment.courseCode},${assignment.courseName},${assignment.assignmentTitle},${assignment.description},${assignment.dueDate},${assignment.submissionDate},${assignment.status},${assignment.grade},${assignment.feedback},${assignment.pointsPossible},${assignment.pointsEarned}\n")
                }
            }
        } catch (e: Exception) {
            Log.e("CsvAssignmentStore", "Error saving assignments", e)
        }
    }
    
    fun getStudentAssignments(context: Context, studentId: String): List<Assignment> {
        ensureLoaded(context)
        return assignments?.filter { it.studentId == studentId } ?: emptyList()
    }
    
    fun getAssignmentsByStatus(context: Context, studentId: String, status: String): List<Assignment> {
        return getStudentAssignments(context, studentId).filter { it.status == status }
    }
    
    fun getPendingAssignments(context: Context, studentId: String): List<Assignment> {
        return getAssignmentsByStatus(context, studentId, "PENDING")
    }
    
    fun getSubmittedAssignments(context: Context, studentId: String): List<Assignment> {
        return getAssignmentsByStatus(context, studentId, "SUBMITTED")
    }
    
    fun getGradedAssignments(context: Context, studentId: String): List<Assignment> {
        return getAssignmentsByStatus(context, studentId, "GRADED")
    }
    
    fun submitAssignment(
        context: Context,
        assignmentId: String,
        studentId: String
    ): Boolean {
        try {
            ensureLoaded(context)
            val assignment = assignments?.find { it.assignmentId == assignmentId && it.studentId == studentId }
            if (assignment != null) {
                val updatedAssignment = assignment.copy(
                    status = "SUBMITTED",
                    submissionDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                )
                val index = assignments?.indexOf(assignment) ?: -1
                if (index >= 0) {
                    assignments?.set(index, updatedAssignment)
                    saveAssignments(context)
                    Log.d("CsvAssignmentStore", "Assignment submitted: $assignmentId")
                    return true
                }
            }
            return false
        } catch (e: Exception) {
            Log.e("CsvAssignmentStore", "Error submitting assignment", e)
            return false
        }
    }
    
    fun gradeAssignment(
        context: Context,
        assignmentId: String,
        grade: String,
        feedback: String,
        pointsEarned: Int
    ): Boolean {
        try {
            ensureLoaded(context)
            val assignment = assignments?.find { it.assignmentId == assignmentId }
            if (assignment != null) {
                val updatedAssignment = assignment.copy(
                    status = "GRADED",
                    grade = grade,
                    feedback = feedback,
                    pointsEarned = pointsEarned
                )
                val index = assignments?.indexOf(assignment) ?: -1
                if (index >= 0) {
                    assignments?.set(index, updatedAssignment)
                    saveAssignments(context)
                    Log.d("CsvAssignmentStore", "Assignment graded: $assignmentId")
                    return true
                }
            }
            return false
        } catch (e: Exception) {
            Log.e("CsvAssignmentStore", "Error grading assignment", e)
            return false
        }
    }
    
    fun getAssignmentSummary(context: Context, studentId: String): Map<String, Int> {
        val assignments = getStudentAssignments(context, studentId)
        return mapOf(
            "total" to assignments.size,
            "pending" to assignments.count { it.status == "PENDING" },
            "submitted" to assignments.count { it.status == "SUBMITTED" },
            "graded" to assignments.count { it.status == "GRADED" }
        )
    }
}
