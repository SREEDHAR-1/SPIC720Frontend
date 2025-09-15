package com.example.unihub.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.core.content.ContextCompat

object UIUtils {
    
    /**
     * Check if device has internet connection
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
    
    /**
     * Show loading state for a button
     */
    fun showButtonLoading(button: Button, loadingText: String = "Loading...") {
        button.isEnabled = false
        button.text = loadingText
        button.alpha = 0.7f
    }
    
    /**
     * Hide loading state for a button
     */
    fun hideButtonLoading(button: Button, originalText: String) {
        button.isEnabled = true
        button.text = originalText
        button.alpha = 1.0f
    }
    
    /**
     * Show loading state for a progress bar
     */
    fun showProgressBar(progressBar: ProgressBar) {
        progressBar.visibility = View.VISIBLE
    }
    
    /**
     * Hide loading state for a progress bar
     */
    fun hideProgressBar(progressBar: ProgressBar) {
        progressBar.visibility = View.GONE
    }
    
    /**
     * Show error toast with proper formatting
     */
    fun showErrorToast(context: Context, message: String) {
        Toast.makeText(context, "❌ $message", Toast.LENGTH_LONG).show()
    }
    
    /**
     * Show success toast with proper formatting
     */
    fun showSuccessToast(context: Context, message: String) {
        Toast.makeText(context, "✅ $message", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Show info toast with proper formatting
     */
    fun showInfoToast(context: Context, message: String) {
        Toast.makeText(context, "ℹ️ $message", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Validate email format
     */
    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    /**
     * Validate password strength
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }
    
    /**
     * Format currency for display
     */
    fun formatCurrency(amount: Double): String {
        return java.text.NumberFormat.getCurrencyInstance(java.util.Locale("en", "IN")).format(amount)
    }
    
    /**
     * Format date for display
     */
    fun formatDate(date: java.util.Date): String {
        return java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(date)
    }
    
    /**
     * Format time for display
     */
    fun formatTime(date: java.util.Date): String {
        return java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(date)
    }
}
















