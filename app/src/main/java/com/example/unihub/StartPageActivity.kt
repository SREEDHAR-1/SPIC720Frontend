package com.example.unihub

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class StartPageActivity : AppCompatActivity() {

    private lateinit var startButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_startpage)

        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        startButton = findViewById(R.id.start_button)
    }

    private fun setupClickListeners() {
        startButton.setOnClickListener {
            // Navigate to Student Login Page
            val intent = Intent(this, StdLoginPageActivity::class.java)
            startActivity(intent)
            // Optional: Add transition animation
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }
}
