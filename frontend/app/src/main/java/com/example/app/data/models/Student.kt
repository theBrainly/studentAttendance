package com.example.app.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Student(
    @SerialName("_id")
    val id: String? = null,
    val name: String,
    val rollno: Int,
    @SerialName("attended_classes")
    val attendedClasses: Int = 0,
    @SerialName("total_classes")
    val totalClasses: Int = 0,
    val percent: Double = 0.0
)

@Serializable
data class StudentRequest(
    val name: String,
    val rollno: Int
)

@Serializable
data class AttendanceUpdate(
    @SerialName("_id")
    val id: String,
    val name: String,
    val rollno: Int,
    @SerialName("attended_class")
    val attendedClass: Int // 0 for absent, 1 for present
)

@Serializable
data class StudentDeleteRequest(
    @SerialName("_id")
    val id: String
)

@Serializable
data class ApiResponse<T>(
    val message: String,
    val students: T? = null,
    val added: Int? = null,
    val errors: Int? = null,
    val updated: Int? = null,
    val deleted: Int? = null,
    val details: ResponseDetails? = null
)

@Serializable
data class ResponseDetails(
    val results: List<OperationResult>? = null,
    val errors: List<OperationError>? = null
)

@Serializable
data class OperationResult(
    val rollno: Int? = null,
    val name: String? = null,
    val message: String? = null,
    val attendance: String? = null
)

@Serializable
data class OperationError(
    val rollno: Int? = null,
    val id: String? = null,
    val message: String
)

@Serializable
data class SimpleApiResponse(
    val message: String,
    val added: Int? = null,
    val errors: Int? = null,
    val updated: Int? = null,
    val deleted: Int? = null
)

@Serializable
data class StudentsResponse(
    val students: List<Student>
)