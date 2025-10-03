package com.example.app.data.repository

import com.example.app.data.api.StudentApi
import com.example.app.data.models.*
import com.example.app.data.network.NetworkModule
import com.example.app.domain.repository.StudentRepository
import com.example.app.utils.NetworkErrorHandler

class StudentRepositoryImpl(
    private val api: StudentApi = NetworkModule.studentApi
) : StudentRepository {
    
    override suspend fun getAllStudents(): Result<List<Student>> {
        return try {
            val response = api.getAllStudents()
            if (response.isSuccessful) {
                val students = response.body()?.students ?: emptyList()
                Result.success(students)
            } else {
                Result.failure(Exception("Failed to fetch students: ${response.message()}"))
            }
        } catch (e: Exception) {
            val errorMessage = NetworkErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    override suspend fun addStudents(students: List<StudentRequest>): Result<String> {
        return try {
            val response = api.addStudents(students)
            if (response.isSuccessful) {
                val message = response.body()?.message ?: "Students added successfully"
                Result.success(message)
            } else {
                Result.failure(Exception("Failed to add students: ${response.message()}"))
            }
        } catch (e: Exception) {
            val errorMessage = NetworkErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }

    override suspend fun updateStudent(student: Student): Result<String> {
        return try {
            val response = api.updateStudent(student)
            if (response.isSuccessful) {
                val message = response.body()?.message ?: "Student updated successfully"
                Result.success(message)
            } else {
                Result.failure(Exception("Failed to update student: ${response.message()}"))
            }
        } catch (e: Exception) {
            val errorMessage = NetworkErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    override suspend fun updateAttendance(attendanceUpdates: List<AttendanceUpdate>): Result<String> {
        return try {
            val response = api.updateAttendance(attendanceUpdates)
            if (response.isSuccessful) {
                val message = response.body()?.message ?: "Attendance updated successfully"
                Result.success(message)
            } else {
                Result.failure(Exception("Failed to update attendance: ${response.message()}"))
            }
        } catch (e: Exception) {
            val errorMessage = NetworkErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    override suspend fun deleteStudents(studentIds: List<String>): Result<String> {
        return try {
            val deleteRequests = studentIds.map { StudentDeleteRequest(it) }
            val response = api.deleteStudents(deleteRequests)
            if (response.isSuccessful) {
                val message = response.body()?.message ?: "Students deleted successfully"
                Result.success(message)
            } else {
                Result.failure(Exception("Failed to delete students: ${response.message()}"))
            }
        } catch (e: Exception) {
            val errorMessage = NetworkErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    override suspend fun generateAttendancePdf(students: List<Student>): Result<String> {
        return try {
            val response = api.generateAttendancePdf(students)
            if (response.isSuccessful) {
                val pdfUrl = response.body()?.message ?: ""
                if (pdfUrl.isNotEmpty()) {
                    Result.success(pdfUrl)
                } else {
                    Result.failure(Exception("PDF URL not received from server"))
                }
            } else {
                Result.failure(Exception("Failed to generate PDF: ${response.message()}"))
            }
        } catch (e: Exception) {
            val errorMessage = NetworkErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    override suspend fun generatePercentagePdf(students: List<Student>): Result<String> {
        return try {
            val response = api.generatePercentagePdf(students)
            if (response.isSuccessful) {
                val pdfUrl = response.body()?.message ?: ""
                if (pdfUrl.isNotEmpty()) {
                    Result.success(pdfUrl)
                } else {
                    Result.failure(Exception("PDF URL not received from server"))
                }
            } else {
                Result.failure(Exception("Failed to generate PDF: ${response.message()}"))
            }
        } catch (e: Exception) {
            val errorMessage = NetworkErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
}