package com.example.app.data.network

object NetworkConstants {
    // Updated to current network IP address
    const val BASE_URL = "http://192.168.0.110:8000/"
    
    // Alternative URLs for different environments
    const val LOCAL_EMULATOR_URL = "http://10.0.2.2:8000/"
    const val PREVIOUS_IP_URL = "http://192.168.40.126:8000/"  // Previous IP (if needed)
    
    // Timeouts
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L
}