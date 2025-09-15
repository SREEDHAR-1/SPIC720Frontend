package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException

class ForgetPassActivity : AppCompatActivity() {

    // UI Components
    private lateinit var backArrow: ImageView
    private lateinit var emailEditText: EditText
    private lateinit var sendOtpButton: Button
    private lateinit var backToLogin: TextView

    // Firebase Authentication
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgetpass)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()
        
        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        backArrow = findViewById(R.id.backArrow)
        emailEditText = findViewById(R.id.emailEditText)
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

        // Send password reset email using Firebase Auth
        sendPasswordResetEmail(email)
    }

    private fun isValidEmailFormat(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun sendPasswordResetEmail(email: String) {
        // Show loading state
        sendOtpButton.isEnabled = false
        sendOtpButton.text = "Sending..."

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                sendOtpButton.isEnabled = true
                sendOtpButton.text = "Send Reset Link"
                
                if (task.isSuccessful) {
                    // Password reset email sent successfully
                    Toast.makeText(this, "Password reset email sent to $email", Toast.LENGTH_LONG).show()
                    navigateToLogin()
                } else {
                    // Handle errors
                    val exception = task.exception
                    when (exception) {
                        is FirebaseAuthInvalidUserException -> {
                            // User doesn't exist
                            navigateToErrorPage(email)
                        }
                        else -> {
                            // Other errors
                            Toast.makeText(this, "Failed to send reset email: ${exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
    }


    private fun navigateToErrorPage(email: String) {
        val intent = Intent(this, ForgetPassErrorPageActivity::class.java)
        intent.putExtra("EMAIL", email)
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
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
