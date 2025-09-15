package com.example.unihub.models

import java.util.Date

data class Enrollment(
    val enrollmentId: String = "",
    val userId: String = "",
    val courseId: String = "",
    val slotId: String = "",
    val status: String = "", // Pending, Approved, Rejected, Dropped
    val enrolledAt: Date = Date(),
    val approvedAt: Date? = null,
    val approvedBy: String = "",
    val semester: String = "",
    val academicYear: String = ""
)

