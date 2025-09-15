package com.example.unihub.utils

import android.content.Context
import android.util.Log

data class CsvUser(
    val loginId: String,
    val password: String,
    val department: String,
    val fullName: String,
    val registerNumber: String,
    val collegeName: String,
    val program: String,
    val joinYear: String,
    val admissionDate: String,
    val phone: String
)

object CsvUserStore {
    private const val ASSET_FILE = "users.csv"
    private var usersByLoginId: MutableMap<String, CsvUser>? = null

    private fun ensureLoaded(context: Context) {
        if (usersByLoginId != null) return
        usersByLoginId = mutableMapOf()
        
        // First try to load from updated CSV file (if password was changed)
        val updatedFile = context.filesDir.resolve("users_updated.csv")
        if (updatedFile.exists()) {
            try {
                updatedFile.bufferedReader().useLines { lines ->
                    lines.drop(1).forEach { line ->
                        val row = parseCsvLine(line)
                        if (row.size >= 10) {
                            val user = CsvUser(
                                loginId = row[0].trim(),
                                password = row[1].trim(),
                                department = row[2].trim(),
                                fullName = row[3].trim(),
                                registerNumber = row[4].trim(),
                                collegeName = row[5].trim(),
                                program = row[6].trim(),
                                joinYear = row[7].trim(),
                                admissionDate = row[8].trim(),
                                phone = row[9].trim()
                            )
                            if (user.loginId.isNotEmpty()) {
                                usersByLoginId!![user.loginId.lowercase()] = user
                            }
                        }
                    }
                }
                Log.d("CsvUserStore", "Loaded ${usersByLoginId!!.size} users from updated CSV")
                return
            } catch (e: Exception) {
                Log.e("CsvUserStore", "Failed to load updated CSV, falling back to assets: ${e.message}")
            }
        }
        
        // Fallback to assets if updated file doesn't exist or failed to load
        try {
            context.assets.open(ASSET_FILE).bufferedReader().useLines { lines ->
                lines.drop(1).forEach { line ->
                    val row = parseCsvLine(line)
                    if (row.size >= 10) {
                        val user = CsvUser(
                            loginId = row[0].trim(),
                            password = row[1].trim(),
                            department = row[2].trim(),
                            fullName = row[3].trim(),
                            registerNumber = row[4].trim(),
                            collegeName = row[5].trim(),
                            program = row[6].trim(),
                            joinYear = row[7].trim(),
                            admissionDate = row[8].trim(),
                            phone = row[9].trim()
                        )
                        if (user.loginId.isNotEmpty()) {
                            usersByLoginId!![user.loginId.lowercase()] = user
                        }
                    }
                }
            }
            Log.d("CsvUserStore", "Loaded ${usersByLoginId!!.size} users from assets CSV")
        } catch (e: Exception) {
            Log.e("CsvUserStore", "Failed to load users.csv: ${e.message}")
            usersByLoginId = mutableMapOf()
        }
    }

    fun authenticate(context: Context, loginId: String, password: String): CsvUser? {
        ensureLoaded(context)
        val user = usersByLoginId!![loginId.lowercase()] ?: return null
        return if (user.password == password) user else null
    }
    
    fun getUserByLoginId(context: Context, loginId: String): CsvUser? {
        ensureLoaded(context)
        return usersByLoginId?.get(loginId.lowercase())
    }
    
    fun updateUserPassword(context: Context, loginId: String, newPassword: String): Boolean {
        try {
            ensureLoaded(context)
            val user = usersByLoginId?.get(loginId.lowercase()) ?: return false
            
            // Update the user object with new password
            val updatedUser = user.copy(password = newPassword)
            usersByLoginId!![loginId.lowercase()] = updatedUser
            
            // Write updated data back to CSV file
            writeUsersToCsv(context)
            
            Log.d("CsvUserStore", "Password updated for user: $loginId")
            return true
        } catch (e: Exception) {
            Log.e("CsvUserStore", "Failed to update password: ${e.message}")
            return false
        }
    }

    fun updateUserPhone(context: Context, loginId: String, newPhone: String): Boolean {
        try {
            ensureLoaded(context)
            val user = usersByLoginId?.get(loginId.lowercase()) ?: return false
            val updatedUser = user.copy(phone = newPhone)
            usersByLoginId!![loginId.lowercase()] = updatedUser
            writeUsersToCsv(context)
            Log.d("CsvUserStore", "Phone updated for user: $loginId -> $newPhone")
            return true
        } catch (e: Exception) {
            Log.e("CsvUserStore", "Failed to update phone: ${e.message}")
            return false
        }
    }
    
    private fun writeUsersToCsv(context: Context) {
        try {
            val csvContent = StringBuilder()
            // Add header
            csvContent.appendLine("login_id,password,department,full_name,register_number,college_name,program,join_year,admission_date,phone")
            
            // Add user data
            usersByLoginId?.values?.forEach { user ->
                csvContent.appendLine("${user.loginId},${user.password},${user.department},${user.fullName},${user.registerNumber},${user.collegeName},${user.program},${user.joinYear},${user.admissionDate},${user.phone}")
            }
            
            // Write to internal storage (since we can't write to assets)
            val file = context.filesDir.resolve("users_updated.csv")
            file.writeText(csvContent.toString())
            
            Log.d("CsvUserStore", "Updated users written to: ${file.absolutePath}")
        } catch (e: Exception) {
            Log.e("CsvUserStore", "Failed to write users to CSV: ${e.message}")
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        // Simple CSV split that supports quoted fields without commas inside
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


