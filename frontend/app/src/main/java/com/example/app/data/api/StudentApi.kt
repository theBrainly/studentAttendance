package com.example.app.data.api

import com.example.app.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface StudentApi {
    
    @GET("get")
    suspend fun getAllStudents(): Response<StudentsResponse>
    
    @POST("add")
    suspend fun addStudents(@Body students: List<StudentRequest>): Response<SimpleApiResponse>
    
    @PUT("update")
    suspend fun updateAttendance(@Body attendanceUpdates: List<AttendanceUpdate>): Response<SimpleApiResponse>
    
    @PUT("updateInfo")
    suspend fun updateStudent(@Body student: Student): Response<SimpleApiResponse>
    
    @HTTP(method = "DELETE", path = "delete", hasBody = true)
    suspend fun deleteStudents(@Body students: List<StudentDeleteRequest>): Response<SimpleApiResponse>
    
    @POST("genPdf")
    suspend fun generateAttendancePdf(@Body students: List<Student>): Response<SimpleApiResponse>
    
    @POST("percentPdf")
    suspend fun generatePercentagePdf(@Body students: List<Student>): Response<SimpleApiResponse>
}