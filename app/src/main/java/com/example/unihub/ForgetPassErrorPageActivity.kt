package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ForgetPassErrorPageActivity : AppCompatActivity() {

    // UI Components
    private lateinit var backArrow: ImageView
    private lateinit var emailEditText: EditText
    private lateinit var errorText: TextView
    private lateinit var sendOtpButton: Button
    private lateinit var backToLogin: TextView

    // Sample valid email (in real app, this would be from database/API)
    private val validEmail = "student@university.edu"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgetpasserrorpage)

        initializeViews()
        setupClickListeners()
        showErrorMessage()
    }

    private fun initializeViews() {
        backArrow = findViewById(R.id.backArrow)
        emailEditText = findViewById(R.id.emailEditText)
        errorText = findViewById(R.id.errorText)
        sendOtpButton = findViewById(R.id.sendOtpButton)
        backToLogin = findViewById(R.id.backToLogin)
    }

    private fun setupClickListeners() {
        // Back arrow click listener
        backArrow.setOnClickListener {
            onBackPressed()
        }

        // Send OTP button click listener
        sendOtpButton.setOnClickListener {
            performEmailValidation()
        }

        // Back to login click listener
        backToLogin.setOnClickListener {
            navigateToLogin()
        }
    }

    private fun showErrorMessage() {
        errorText.visibility = TextView.VISIBLE
        errorText.text = "Invalid email address"
    }

    private fun performEmailValidation() {
        val email = emailEditText.text.toString().trim()

        // Validate email field
        if (email.isEmpty()) {
            emailEditText.error = "Please enter your email address"
            emailEditText.requestFocus()
            return
        }

        // Validate email format
        if (!isValidEmailFormat(email)) {
            emailEditText.error = "Please enter a valid email address"
            emailEditText.requestFocus()
            return
        }

        // Validate email against database
        if (isValidEmail(email)) {
            // Valid email - navigate to OTP verification
            navigateToOtpVerification(email)
        } else {
            // Still invalid - show error message
            showEmailError()
        }
    }

    private fun isValidEmailFormat(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidEmail(email: String): Boolean {
        // In a real app, this would validate against a database or API
        return email == validEmail
    }

    private fun navigateToOtpVerification(email: String) {
        // OTP verification feature not available; simulate reset flow and return to login
        Toast.makeText(this, "Password reset link sent to $email", Toast.LENGTH_SHORT).show()
        navigateToLogin()
    }

    private fun showEmailError() {
        errorText.visibility = TextView.VISIBLE
        errorText.text = "Invalid email address"
        
        // Clear email field
        emailEditText.text?.clear()
        emailEditText.requestFocus()
        
        // Show toast message
        Toast.makeText(this, "Email not found. Please check and try again.", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, StdLoginPageActivity::class.java)
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
