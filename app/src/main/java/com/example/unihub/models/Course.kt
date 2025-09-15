package com.example.unihub.models

import java.util.Date

data class Course(
    val courseId: String = "",
    val courseCode: String = "",
    val courseName: String = "",
    val professor: String = "",
    val professorId: String = "",
    val credits: Int = 0,
    val maxSeats: Int = 0,
    val availableSeats: Int = 0,
    val courseType: String = "", // Core, Elective, Lab
    val timeSlot: String = "",
    val room: String = "",
    val description: String = "",
    val prerequisites: List<String> = emptyList(),
    val semester: String = "",
    val academicYear: String = "",
    val isActive: Boolean = true,
    val createdAt: Date = Date()
)

