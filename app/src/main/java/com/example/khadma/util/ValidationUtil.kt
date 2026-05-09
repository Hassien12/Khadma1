package com.example.khadma.util

import android.util.Patterns

object ValidationUtil {

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        // Password must contain uppercase, lowercase, digit, special character, no spaces, 6+ chars, and no triple repeated characters
        val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#\$%^&+=!])(?=\\S+$).{6,}$"
        val hasTripleRepeated = containsTripleRepeated(password)
        return password.isNotBlank() && password.matches(Regex(passwordPattern)) && !hasTripleRepeated
    }

    private fun containsTripleRepeated(password: String): Boolean {
        if (password.length < 3) return false
        for (i in 0 until password.length - 2) {
            if (password[i] == password[i + 1] && password[i] == password[i + 2]) {
                return true
            }
        }
        return false
    }

    fun isValidPhone(phone: String): Boolean {
        return phone.isNotBlank() && Patterns.PHONE.matcher(phone).matches()
    }

    fun isNotEmpty(text: String): Boolean {
        return text.trim().isNotEmpty()
    }

    fun isValidNumber(text: String): Boolean {
        return text.isNotEmpty() && text.all { it.isDigit() }
    }
}
