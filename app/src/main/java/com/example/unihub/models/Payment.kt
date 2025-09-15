package com.example.unihub.models

import java.util.Date

data class Payment(
    val paymentId: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val paymentMethod: String = "", // e.g., "Credit Card", "Debit Card", "UPI", "Net Banking"
    val status: String = "Pending", // e.g., "Pending", "Completed", "Failed", "Refunded"
    val timestamp: Long = System.currentTimeMillis(),
    val transactionId: String? = null,
    val fees: List<FeeItem> = emptyList(),
    val semester: String = "",
    val academicYear: String = ""
)

data class FeeItem(
    val feeType: String = "", // e.g., "Tuition Fee", "Library Fee", "Lab Fee"
    val amount: Double = 0.0,
    val isSelected: Boolean = false
)
