package com.example.unihub.models

import java.util.Date

data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val rollNumber: String = "",
    val department: String = "",
    val year: String = "",
    val phoneNumber: String = "",
    val profileImageUrl: String = "",
    val isAdmin: Boolean = false,
    val createdAt: Date = Date(),
    val lastLoginAt: Date = Date()
)

