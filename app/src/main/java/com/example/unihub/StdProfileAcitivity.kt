package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.unihub.utils.CsvUserStore

class StdProfileAcitivity : AppCompatActivity() {
    
    // UI Components
    private lateinit var backButton: ImageButton
    private lateinit var editProfileButton: TextView
    private lateinit var signOutButton: Button
    
    // Profile fields (read-only)
    private lateinit var fullName: EditText
    private lateinit var studentId: EditText
    private lateinit var emailField: EditText
    private lateinit var phone: EditText
    private lateinit var university: EditText
    private lateinit var department: EditText
    private lateinit var year: EditText
    private lateinit var admissionDate: EditText
    
    // Additional Settings - Removed as not in layout
    
    // Change Password
    private lateinit var currentPassword: EditText
    private lateinit var newPassword: EditText
    private lateinit var confirmPassword: EditText
    
    // Eye icons for password visibility
    private lateinit var currentPasswordEye: ImageView
    private lateinit var newPasswordEye: ImageView
    private lateinit var confirmPasswordEye: ImageView
    
    private var isEditMode = false
    private var isCurrentPasswordVisible = false
    private var isNewPasswordVisible = false
    private var isConfirmPasswordVisible = false
    
    private var currentUser: com.example.unihub.utils.CsvUser? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stdpro)
        
        initializeViews()
        setupClickListeners()
        loadUserDataFromIntent()
        setEditMode(false)
    }
    
    private fun initializeViews() {
        try {
            // Navigation
            backButton = findViewById(R.id.back_button)
            editProfileButton = findViewById(R.id.save_button)
            signOutButton = findViewById(R.id.sign_out)
            
            // Profile fields
            fullName = findViewById(R.id.full_name)
            studentId = findViewById(R.id.student_id)
            emailField = findViewById<EditText>(R.id.email)
            phone = findViewById(R.id.phone)
            university = findViewById(R.id.university)
            department = findViewById(R.id.department)
            year = findViewById(R.id.year)
            admissionDate = findViewById(R.id.admission_date)
            
            // Additional Settings

            
            // Change Password
            currentPassword = findViewById(R.id.current_password)
            newPassword = findViewById(R.id.new_password)
            confirmPassword = findViewById(R.id.confirm_password)
            
            // Eye icons
            currentPasswordEye = findViewById(R.id.current_password_eye)
            newPasswordEye = findViewById(R.id.new_password_eye)
            confirmPasswordEye = findViewById(R.id.confirm_password_eye)
            
            Log.d("StdProfile", "All views initialized successfully")
        } catch (e: Exception) {
            Log.e("StdProfile", "Error initializing views: ${e.message}")
            Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupClickListeners() {
        try {
            // Back button
            backButton.setOnClickListener {
                Log.d("StdProfile", "Back button clicked")
                finish()
            }
            
            // Edit Profile button
            editProfileButton.setOnClickListener {
                Log.d("StdProfile", "Edit Profile button clicked")
                toggleEditMode()
            }
            
            // Sign Out button
            signOutButton.setOnClickListener {
                Log.d("StdProfile", "Sign Out button clicked")
                showSignOutConfirmation()
            }
            
            // Additional Settings switches - Removed as not in layout
            
            // Eye icon click listeners for password visibility
            currentPasswordEye.setOnClickListener {
                Log.d("StdProfile", "Current password eye clicked")
                togglePasswordVisibility(currentPassword, currentPasswordEye, isCurrentPasswordVisible)
                isCurrentPasswordVisible = !isCurrentPasswordVisible
            }
            
            newPasswordEye.setOnClickListener {
                Log.d("StdProfile", "New password eye clicked")
                togglePasswordVisibility(newPassword, newPasswordEye, isNewPasswordVisible)
                isNewPasswordVisible = !isNewPasswordVisible
            }
            
            confirmPasswordEye.setOnClickListener {
                Log.d("StdProfile", "Confirm password eye clicked")
                togglePasswordVisibility(confirmPassword, confirmPasswordEye, isConfirmPasswordVisible)
                isConfirmPasswordVisible = !isConfirmPasswordVisible
            }
            
            Log.d("StdProfile", "All click listeners set up successfully")
        } catch (e: Exception) {
            Log.e("StdProfile", "Error setting up click listeners: ${e.message}")
            Toast.makeText(this, "Error setting up click listeners", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadUserDataFromIntent() {
        try {
            val userId = intent.getStringExtra("USER_ID") ?: ""
            if (userId.isEmpty()) {
                Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            // Always fetch the freshest data from CsvUserStore so updates (e.g., phone) reflect
            val user = CsvUserStore.getUserByLoginId(this, userId)
            if (user == null) {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            currentUser = user
            populateUserData(user)
        } catch (e: Exception) {
            Log.e("StdProfile", "Error loading user data: ${e.message}")
            Toast.makeText(this, "Error loading profile data", Toast.LENGTH_SHORT).show()
        }
    }

    private fun populateUserData(user: com.example.unihub.utils.CsvUser) {
        fullName.setText(user.fullName)
        studentId.setText(user.registerNumber)
        emailField.setText(user.loginId)
        phone.setText(user.phone)
        university.setText(user.collegeName)
        department.setText(user.department)
        year.setText(user.joinYear)
        admissionDate.setText(user.admissionDate)
    }
    
    private fun toggleEditMode() {
        isEditMode = !isEditMode
        setEditMode(isEditMode)
        
        if (isEditMode) {
            editProfileButton.text = "Save"
            Toast.makeText(this, "Edit mode enabled", Toast.LENGTH_SHORT).show()
        } else {
            editProfileButton.text = "Edit Profile"
            saveProfileChanges()
            Toast.makeText(this, "Changes saved", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setEditMode(editMode: Boolean) {
        // Profile fields remain read-only (as per requirement)
        fullName.isEnabled = false
        studentId.isEnabled = false
        emailField.isEnabled = false
        phone.isEnabled = editMode // Allow phone editing
        university.isEnabled = false
        department.isEnabled = false
        year.isEnabled = false
        admissionDate.isEnabled = false
        
        // Enable/disable password fields
        
        currentPassword.isEnabled = editMode
        newPassword.isEnabled = editMode
        confirmPassword.isEnabled = editMode
        
        // Clear password fields when entering edit mode
        if (editMode) {
            currentPassword.text.clear()
            newPassword.text.clear()
            confirmPassword.text.clear()
            
            // Reset password visibility states
            isCurrentPasswordVisible = false
            isNewPasswordVisible = false
            isConfirmPasswordVisible = false
            
            // Reset eye icons to show state
            currentPasswordEye.setImageResource(R.drawable.eye)
            newPasswordEye.setImageResource(R.drawable.eye)
            confirmPasswordEye.setImageResource(R.drawable.eye)
        }
    }
    
    private fun saveProfileChanges() {
        try {
            // Save phone number if changed
            val newPhone = phone.text.toString().trim()
            if (newPhone.isNotEmpty() && newPhone != currentUser?.phone) {
                val loginId = currentUser?.loginId ?: intent.getStringExtra("USER_ID") ?: ""
                if (loginId.isNotEmpty()) {
                    val saved = CsvUserStore.updateUserPhone(this, loginId, newPhone)
                    if (saved) {
                        currentUser = currentUser?.copy(phone = newPhone)
                        Log.d("StdProfile", "Phone number updated and saved: $newPhone")
                    } else {
                        Log.e("StdProfile", "Failed to save phone update")
                        Toast.makeText(this, "Failed to save phone", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            
            // Save additional settings
            saveSettings()
            
            // Handle password change if in edit mode
            if (isEditMode) {
                handlePasswordChange()
            }
            
            Log.d("StdProfile", "Profile changes saved")
        } catch (e: Exception) {
            Log.e("StdProfile", "Error saving profile changes: ${e.message}")
            Toast.makeText(this, "Error saving changes", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun saveSettings() {
        try {
            // In a real app, save to SharedPreferences or database
            // Settings removed as UI elements not in layout
            
            Log.d("StdProfile", "Settings saved")
        } catch (e: Exception) {
            Log.e("StdProfile", "Error saving settings: ${e.message}")
        }
    }
    
    private fun handlePasswordChange() {
        try {
            val currentPass = currentPassword.text.toString()
            val newPass = newPassword.text.toString()
            val confirmPass = confirmPassword.text.toString()
            
            // Check if password fields are filled
            if (currentPass.isNotEmpty() || newPass.isNotEmpty() || confirmPass.isNotEmpty()) {
                // Validate password change
                if (currentPass.isEmpty()) {
                    Toast.makeText(this, "Please enter current password", Toast.LENGTH_SHORT).show()
                    return
                }
                
                if (newPass.isEmpty()) {
                    Toast.makeText(this, "Please enter new password", Toast.LENGTH_SHORT).show()
                    return
                }
                
                if (confirmPass.isEmpty()) {
                    Toast.makeText(this, "Please confirm new password", Toast.LENGTH_SHORT).show()
                    return
                }
                
                if (newPass != confirmPass) {
                    Toast.makeText(this, "New passwords do not match", Toast.LENGTH_SHORT).show()
                    return
                }
                
                if (newPass.length < 6) {
                    Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                    return
                }
                
                // In a real app, verify current password and update
                if (verifyCurrentPassword(currentPass)) {
                    updatePassword(newPass)
                    Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Log.e("StdProfile", "Error handling password change: ${e.message}")
            Toast.makeText(this, "Error changing password", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun verifyCurrentPassword(currentPass: String): Boolean {
        // Verify against stored password from CSV
        val userId = intent.getStringExtra("USER_ID") ?: return false
        val user = CsvUserStore.getUserByLoginId(this, userId)
        return user?.password == currentPass
    }
    
    private fun updatePassword(newPass: String) {
        // Update password in CSV file
        val userId = intent.getStringExtra("USER_ID") ?: return
        val success = CsvUserStore.updateUserPassword(this, userId, newPass)
        
        if (success) {
            Log.d("StdProfile", "Password updated successfully in CSV")
            Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show()
        } else {
            Log.e("StdProfile", "Failed to update password in CSV")
            Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showSignOutConfirmation() {
        try {
            AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Yes") { _, _ ->
                    performSignOut()
                }
                .setNegativeButton("No", null)
                .show()
        } catch (e: Exception) {
            Log.e("StdProfile", "Error showing sign out dialog: ${e.message}")
        }
    }
    
    private fun performSignOut() {
        try {
            // Clear user data and navigate to login
            val intent = Intent(this, StdLoginPageActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            
            Log.d("StdProfile", "User signed out successfully")
            Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("StdProfile", "Error during sign out: ${e.message}")
            Toast.makeText(this, "Error signing out", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun togglePasswordVisibility(editText: EditText, eyeIcon: ImageView, isVisible: Boolean) {
        try {
            if (isVisible) {
                // Hide password
                editText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                eyeIcon.setImageResource(R.drawable.eye)
                Log.d("StdProfile", "Password hidden")
            } else {
                // Show password
                editText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                eyeIcon.setImageResource(R.drawable.eye_off)
                Log.d("StdProfile", "Password shown")
            }
            
            // Move cursor to end of text
            editText.setSelection(editText.text.length)
        } catch (e: Exception) {
            Log.e("StdProfile", "Error toggling password visibility: ${e.message}")
        }
    }
}


