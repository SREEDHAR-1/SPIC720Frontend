package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.textfield.TextInputEditText
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.example.unihub.utils.CsvUserStore
import com.example.unihub.database.FirestoreHelper
import com.example.unihub.models.User
import com.example.unihub.utils.UIUtils

class StdLoginPageActivity : AppCompatActivity() {

    // UI Components
    private lateinit var backButton: ImageButton
    private lateinit var userIdInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var loginButton: Button
    private lateinit var forgotPasswordText: TextView

    // Firebase Authentication
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stdloginpage)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()
        
        initializeViews()
        setupClickListeners()
        
        // Check if user is already logged in
        checkCurrentUser()
    }

    private fun initializeViews() {
        backButton = findViewById(R.id.back_button)
        userIdInput = findViewById(R.id.user_id_input)
        passwordInput = findViewById(R.id.password_input)
        loginButton = findViewById(R.id.login_button)
        forgotPasswordText = findViewById(R.id.forgot_password_text)
    }

    private fun setupClickListeners() {
        // Back button click listener
        backButton.setOnClickListener {
            onBackPressed()
        }

        // Login button click listener
        loginButton.setOnClickListener {
            performLogin()
        }

        // Forgot password click listener
        forgotPasswordText.setOnClickListener {
            showForgotPasswordMessage()
        }
        
        // Admin login functionality removed - AdminLoginActivity deleted
    }

    private fun performLogin() {
        val email = userIdInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()

        // Validate input fields
        if (email.isEmpty()) {
            userIdInput.error = "Please enter your email"
            userIdInput.requestFocus()
            return
        }

        if (!UIUtils.isValidEmail(email)) {
            userIdInput.error = "Please enter a valid email address"
            userIdInput.requestFocus()
            return
        }

        if (password.isEmpty()) {
            passwordInput.error = "Please enter your password"
            passwordInput.requestFocus()
            return
        }

        if (!UIUtils.isValidPassword(password)) {
            passwordInput.error = "Password must be at least 6 characters"
            passwordInput.requestFocus()
            return
        }

        // Show loading state
        UIUtils.showButtonLoading(loginButton, "Logging in...")

        // Authenticate against local CSV store
        val csvUser = CsvUserStore.authenticate(this, email, password)
        UIUtils.hideButtonLoading(loginButton, "Login")
        if (csvUser != null) {
            UIUtils.showSuccessToast(this, "Login successful!")
            navigateToDashboardWithCsv(csvUser)
        } else {
            navigateToLoginError()
        }
    }

    private fun checkCurrentUser() {
        // Firebase session is not used for navigation in CSV auth mode
    }

    private fun showCreateAccountDialog(email: String, password: String) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Create New Account")
            .setMessage("No account found with this email. Would you like to create a new account?")
            .setPositiveButton("Create Account") { _, _ ->
                createNewAccount(email, password)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun createNewAccount(email: String, password: String) {
        UIUtils.showButtonLoading(loginButton, "Creating account...")
        
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                UIUtils.hideButtonLoading(loginButton, "Login")
                
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        UIUtils.showSuccessToast(this, "Account created. Please log in.")
                        // Return to login page
                        startActivity(Intent(this, StdLoginPageActivity::class.java))
                        finish()
                    }
                } else {
                    val errorMessage = task.exception?.message ?: "Account creation failed"
                    UIUtils.showErrorToast(this, "Failed to create account: $errorMessage")
                }
            }
    }

    private fun navigateToDashboardWithCsv(user: com.example.unihub.utils.CsvUser) {
        val intent = Intent(this, StdDashboardActivity::class.java)
        intent.putExtra("USER_ID", user.loginId)
        intent.putExtra("FULL_NAME", user.fullName)
        intent.putExtra("REGISTER_NUMBER", user.registerNumber)
        intent.putExtra("DEPARTMENT", user.department)
        intent.putExtra("COLLEGE_NAME", user.collegeName)
        intent.putExtra("PROGRAM", user.program)
        intent.putExtra("JOIN_YEAR", user.joinYear)
        intent.putExtra("ADMISSION_DATE", user.admissionDate)
        intent.putExtra("PHONE", user.phone)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun navigateToLoginError() {
        val intent = Intent(this, StdLoginErrorActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    private fun showForgotPasswordMessage() {
        // Navigate to forgot password page
        val intent = Intent(this, ForgetPassActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
