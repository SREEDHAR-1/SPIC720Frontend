package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class StdLoginErrorActivity : AppCompatActivity() {

    // UI Components
    private lateinit var backButton: ImageButton
    private lateinit var userIdEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var togglePassword: ImageView
    private lateinit var loginButton: Button
    private lateinit var forgotPassword: TextView
    private lateinit var errorMessageText: TextView

    // Sample valid credentials (in real app, this would be from database/API)
    private val validUserId = "student123"
    private val validPassword = "password123"
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stdloginerror)

        initializeViews()
        setupClickListeners()
        showErrorMessage()
    }

    private fun initializeViews() {
        backButton = findViewById(R.id.back_button)
        userIdEditText = findViewById(R.id.userIdEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        togglePassword = findViewById(R.id.togglePassword)
        loginButton = findViewById(R.id.loginButton)
        forgotPassword = findViewById(R.id.forgotPassword)
        errorMessageText = findViewById(R.id.errorMessageText)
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

        // Toggle password visibility
        togglePassword.setOnClickListener {
            togglePasswordVisibility()
        }

        // Forgot password click listener
        forgotPassword.setOnClickListener {
            showForgotPasswordMessage()
        }
    }

    private fun showErrorMessage() {
        errorMessageText.visibility = View.VISIBLE
        errorMessageText.text = "Invalid User ID or Password. Please try again."
    }

    private fun performLogin() {
        val userId = userIdEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        // Validate input fields
        if (userId.isEmpty()) {
            userIdEditText.error = "Please enter your User ID"
            userIdEditText.requestFocus()
            return
        }

        if (password.isEmpty()) {
            passwordEditText.error = "Please enter your password"
            passwordEditText.requestFocus()
            return
        }

        // Validate credentials
        if (isValidCredentials(userId, password)) {
            // Successful login - navigate to dashboard
            navigateToDashboard(userId)
        } else {
            // Still invalid - show error message
            showLoginError()
        }
    }

    private fun isValidCredentials(userId: String, password: String): Boolean {
        // In a real app, this would validate against a database or API
        return userId == validUserId && password == validPassword
    }

    private fun navigateToDashboard(userId: String) {
        val intent = Intent(this, com.example.unihub.StdDashboardActivity::class.java)
        intent.putExtra("USER_ID", userId)
        startActivity(intent)
        finish() // Close error page
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun showLoginError() {
        errorMessageText.visibility = View.VISIBLE
        errorMessageText.text = "Invalid User ID or Password. Please try again."
        
        // Clear password field
        passwordEditText.text?.clear()
        passwordEditText.requestFocus()
        
        // Show toast message
        Toast.makeText(this, "Invalid credentials. Please check and try again.", Toast.LENGTH_SHORT).show()
    }

    private fun togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Hide password
            passwordEditText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            togglePassword.setImageResource(R.drawable.eye)
            isPasswordVisible = false
        } else {
            // Show password
            passwordEditText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            togglePassword.setImageResource(R.drawable.eye)
            isPasswordVisible = true
        }
        
        // Move cursor to end
        passwordEditText.setSelection(passwordEditText.text?.length ?: 0)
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
