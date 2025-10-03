package com.example.app.presentation.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object StudentList : Screen("student_list")
    object AddStudent : Screen("add_student")
    object EditStudent : Screen("edit_student/{studentId}") {
        fun createRoute(studentId: String) = "edit_student/$studentId"
    }
    object Attendance : Screen("attendance")
    object Reports : Screen("reports")
    object PdfViewer : Screen("pdf_viewer/{pdfUrl}") {
        fun createRoute(pdfUrl: String) = "pdf_viewer/$pdfUrl"
    }
}