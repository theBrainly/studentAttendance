package com.example.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.models.AttendanceUpdate
import com.example.app.data.models.Student
import com.example.app.data.repository.StudentRepositoryImpl
import com.example.app.domain.repository.StudentRepository
import com.example.app.utils.Constants
import com.example.app.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttendanceViewModel(
    private val repository: StudentRepository = StudentRepositoryImpl()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val uiState: StateFlow<UiState<String>> = _uiState.asStateFlow()
    
    private val _studentsState = MutableStateFlow<UiState<List<Student>>>(UiState.Idle)
    val studentsState: StateFlow<UiState<List<Student>>> = _studentsState.asStateFlow()
    
    private val _attendanceMap = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val attendanceMap: StateFlow<Map<String, Boolean>> = _attendanceMap.asStateFlow()
    
    private val _selectedDate = MutableStateFlow(Date())
    val selectedDate: StateFlow<Date> = _selectedDate.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _filteredStudents = MutableStateFlow<List<Student>>(emptyList())
    val filteredStudents: StateFlow<List<Student>> = _filteredStudents.asStateFlow()
    
    private val _allStudents = MutableStateFlow<List<Student>>(emptyList())

    init {
        loadStudents()
    }
    
    fun loadStudents() {
        viewModelScope.launch {
            _studentsState.value = UiState.Loading
            repository.getAllStudents()
                .onSuccess { students ->
                    _allStudents.value = students
                    _studentsState.value = UiState.Success(students)
                    _filteredStudents.value = students
                    _attendanceMap.value = students.associate { it.id!! to false }
                }
                .onFailure { exception ->
                    _studentsState.value = UiState.Error(exception.message ?: "Failed to load students")
                }
        }
    }
    
    fun updateAttendance(studentId: String, isPresent: Boolean) {
        val newMap = _attendanceMap.value.toMutableMap()
        newMap[studentId] = isPresent
        _attendanceMap.value = newMap
    }
    
    fun searchStudents(query: String) {
        _searchQuery.value = query
        _filteredStudents.value = if (query.isBlank()) {
            _allStudents.value
        } else {
            _allStudents.value.filter {
                it.name.contains(query, ignoreCase = true) || it.rollno.toString().contains(query)
            }
        }
    }
    
    fun updateSelectedDate(date: Date) {
        _selectedDate.value = date
    }
    
    fun submitAttendance() {
        val attendanceUpdates = _attendanceMap.value.map { (studentId, isPresent) ->
            val student = _allStudents.value.find { it.id == studentId }!!
            AttendanceUpdate(
                id = studentId,
                name = student.name,
                rollno = student.rollno,
                attendedClass = if (isPresent) Constants.ATTENDANCE_PRESENT else Constants.ATTENDANCE_ABSENT
            )
        }
        
        if (attendanceUpdates.isEmpty()) {
            _uiState.value = UiState.Error("No attendance data to submit")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.updateAttendance(attendanceUpdates)
                .onSuccess { message ->
                    _uiState.value = UiState.Success(message)
                    // Reset attendance
                    _attendanceMap.value = _attendanceMap.value.mapValues { false }
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Failed to submit attendance")
                }
        }
    }
}