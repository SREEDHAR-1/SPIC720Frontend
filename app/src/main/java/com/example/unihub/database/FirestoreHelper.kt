package com.example.unihub.database

import android.util.Log
import com.example.unihub.models.*
import com.example.unihub.models.Payment
import com.example.unihub.models.FeeItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.*

object FirestoreHelper {
    
    private val db = FirebaseFirestore.getInstance()
    
    // Collection names
    private const val USERS_COLLECTION = "users"
    private const val COURSES_COLLECTION = "courses"
    private const val ENROLLMENTS_COLLECTION = "enrollments"
    private const val ATTENDANCE_COLLECTION = "attendance"
    private const val PAYMENTS_COLLECTION = "payments"
    
    // User Operations
    fun createUser(user: User, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(USERS_COLLECTION)
            .document(user.uid)
            .set(user)
            .addOnSuccessListener {
                Log.d("FirestoreHelper", "User created successfully")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error creating user", exception)
                onFailure(exception)
            }
    }
    
    fun getUser(userId: String, onSuccess: (User?) -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(USERS_COLLECTION)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val user = document.toObject(User::class.java)
                    onSuccess(user)
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error getting user", exception)
                onFailure(exception)
            }
    }
    
    fun updateUser(userId: String, updates: Map<String, Any>, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(USERS_COLLECTION)
            .document(userId)
            .update(updates)
            .addOnSuccessListener {
                Log.d("FirestoreHelper", "User updated successfully")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error updating user", exception)
                onFailure(exception)
            }
    }
    
    // Course Operations
    fun createCourse(course: Course, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(COURSES_COLLECTION)
            .add(course)
            .addOnSuccessListener { documentReference ->
                Log.d("FirestoreHelper", "Course created with ID: ${documentReference.id}")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error creating course", exception)
                onFailure(exception)
            }
    }
    
    fun getAllCourses(onSuccess: (List<Course>) -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(COURSES_COLLECTION)
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener { result ->
                val courses = result.toObjects(Course::class.java)
                onSuccess(courses)
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error getting courses", exception)
                onFailure(exception)
            }
    }
    
    fun getCoursesBySlot(slotId: String, onSuccess: (List<Course>) -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(COURSES_COLLECTION)
            .whereEqualTo("timeSlot", slotId)
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener { result ->
                val courses = result.toObjects(Course::class.java)
                onSuccess(courses)
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error getting courses by slot", exception)
                onFailure(exception)
            }
    }
    
    // Enrollment Operations
    fun createEnrollment(enrollment: Enrollment, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(ENROLLMENTS_COLLECTION)
            .add(enrollment)
            .addOnSuccessListener { documentReference ->
                Log.d("FirestoreHelper", "Enrollment created with ID: ${documentReference.id}")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error creating enrollment", exception)
                onFailure(exception)
            }
    }
    
    fun getUserEnrollments(userId: String, onSuccess: (List<Enrollment>) -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(ENROLLMENTS_COLLECTION)
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                val enrollments = result.toObjects(Enrollment::class.java)
                onSuccess(enrollments)
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error getting user enrollments", exception)
                onFailure(exception)
            }
    }
    
    fun updateEnrollmentStatus(enrollmentId: String, status: String, approvedBy: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val updates = mapOf(
            "status" to status,
            "approvedBy" to approvedBy,
            "approvedAt" to Date()
        )
        
        db.collection(ENROLLMENTS_COLLECTION)
            .document(enrollmentId)
            .update(updates)
            .addOnSuccessListener {
                Log.d("FirestoreHelper", "Enrollment status updated")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error updating enrollment status", exception)
                onFailure(exception)
            }
    }
    
    // Attendance Operations
    fun markAttendance(attendance: Attendance, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(ATTENDANCE_COLLECTION)
            .add(attendance)
            .addOnSuccessListener { documentReference ->
                Log.d("FirestoreHelper", "Attendance marked with ID: ${documentReference.id}")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error marking attendance", exception)
                onFailure(exception)
            }
    }
    
    fun getUserAttendance(userId: String, courseId: String, onSuccess: (List<Attendance>) -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(ATTENDANCE_COLLECTION)
            .whereEqualTo("userId", userId)
            .whereEqualTo("courseId", courseId)
            .get()
            .addOnSuccessListener { result ->
                val attendance = result.toObjects(Attendance::class.java)
                onSuccess(attendance)
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error getting user attendance", exception)
                onFailure(exception)
            }
    }

    fun getUserAttendanceByDate(userId: String, date: Date, onSuccess: (List<Attendance>) -> Unit, onFailure: (Exception) -> Unit) {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.time

        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val startOfNextDay = calendar.time

        db.collection(ATTENDANCE_COLLECTION)
            .whereEqualTo("userId", userId)
            .whereGreaterThanOrEqualTo("date", startOfDay)
            .whereLessThan("date", startOfNextDay)
            .get()
            .addOnSuccessListener { result ->
                val attendance = result.toObjects(Attendance::class.java)
                onSuccess(attendance)
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error getting user attendance by date", exception)
                onFailure(exception)
            }
    }
    
    // Payment Operations
    fun createPayment(payment: Payment, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(PAYMENTS_COLLECTION).document(payment.paymentId).set(payment)
            .addOnSuccessListener {
                Log.d("FirestoreHelper", "Payment created successfully")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error creating payment", exception)
                onFailure(exception)
            }
    }
    
    fun getUserPayments(userId: String, onSuccess: (List<Payment>) -> Unit, onFailure: (Exception) -> Unit) {
        db.collection(PAYMENTS_COLLECTION)
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                val payments = result.toObjects(Payment::class.java)
                onSuccess(payments)
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error getting user payments", exception)
                onFailure(exception)
            }
    }
    
    fun updatePaymentStatus(paymentId: String, status: String, transactionId: String? = null, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val updates = hashMapOf<String, Any>(
            "status" to status
        )
        
        if (transactionId != null) {
            updates["transactionId"] = transactionId
        }
        
        db.collection(PAYMENTS_COLLECTION).document(paymentId).update(updates)
            .addOnSuccessListener {
                Log.d("FirestoreHelper", "Payment status updated successfully")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreHelper", "Error updating payment status", exception)
                onFailure(exception)
            }
    }
    
    // Utility Functions
    fun generateId(): String {
        return UUID.randomUUID().toString()
    }
}
