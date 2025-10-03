package com.example.app.domain.repository

import com.example.app.data.models.*

interface StudentRepository {
    suspend fun getAllStudents(): Result<List<Student>>
    suspend fun addStudents(students: List<StudentRequest>): Result<String>
    suspend fun updateStudent(student: Student): Result<String>
    suspend fun updateAttendance(attendanceUpdates: List<AttendanceUpdate>): Result<String>
    suspend fun deleteStudents(studentIds: List<String>): Result<String>
    suspend fun generateAttendancePdf(students: List<Student>): Result<String>
    suspend fun generatePercentagePdf(students: List<Student>): Result<String>
}