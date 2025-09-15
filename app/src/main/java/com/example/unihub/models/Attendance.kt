package com.example.unihub.models

import java.util.Date

data class Attendance(
    val attendanceId: String = "",
    val userId: String = "",
    val courseId: String = "",
    val date: Date = Date(),
    val status: String = "", // Present, Absent, Late
    val markedBy: String = "",
    val remarks: String = "",
    val timeSlot: String = ""
)

