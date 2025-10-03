package com.example.app.utils

object Constants {
    const val ATTENDANCE_PRESENT = 1
    const val ATTENDANCE_ABSENT = 0
    
    // Date format
    const val DATE_FORMAT = "dd/MM/yyyy"
    const val DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm"
    
    // Validation
    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 50
    const val MIN_ROLL_NUMBER = 1
    const val MAX_ROLL_NUMBER = 9999
    
    // Attendance percentage thresholds
    const val DETENTION_THRESHOLD = 75.0
    const val WARNING_THRESHOLD = 80.0
}

object ValidationUtils {
    
    fun isValidName(name: String): Boolean {
        return name.isNotBlank() && 
               name.length >= Constants.MIN_NAME_LENGTH && 
               name.length <= Constants.MAX_NAME_LENGTH &&
               name.all { it.isLetter() || it.isWhitespace() }
    }
    
    fun isValidRollNumber(rollNumber: Int): Boolean {
        return rollNumber in Constants.MIN_ROLL_NUMBER..Constants.MAX_ROLL_NUMBER
    }
    
    fun getNameErrorMessage(name: String): String? {
        return when {
            name.isBlank() -> "Name cannot be empty"
            name.length < Constants.MIN_NAME_LENGTH -> "Name must be at least ${Constants.MIN_NAME_LENGTH} characters"
            name.length > Constants.MAX_NAME_LENGTH -> "Name cannot exceed ${Constants.MAX_NAME_LENGTH} characters"
            !name.all { it.isLetter() || it.isWhitespace() } -> "Name can only contain letters and spaces"
            else -> null
        }
    }
    
    fun getRollNumberErrorMessage(rollNumber: String): String? {
        return when {
            rollNumber.isBlank() -> "Roll number cannot be empty"
            rollNumber.toIntOrNull() == null -> "Roll number must be a valid number"
            !isValidRollNumber(rollNumber.toInt()) -> "Roll number must be between ${Constants.MIN_ROLL_NUMBER} and ${Constants.MAX_ROLL_NUMBER}"
            else -> null
        }
    }
}