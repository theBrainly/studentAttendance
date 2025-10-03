package com.example.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.models.Student
import com.example.app.data.repository.StudentRepositoryImpl
import com.example.app.domain.repository.StudentRepository
import com.example.app.utils.Constants
import com.example.app.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ReportType {
    ATTENDANCE_REPORT,
    DETENTION_REPORT
}

class ReportsViewModel(
    private val repository: StudentRepository = StudentRepositoryImpl()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val uiState: StateFlow<UiState<String>> = _uiState.asStateFlow()
    
    private val _studentsState = MutableStateFlow<UiState<List<Student>>>(UiState.Idle)
    val studentsState: StateFlow<UiState<List<Student>>> = _studentsState.asStateFlow()
    
    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()
    
    private val _detentionStudents = MutableStateFlow<List<Student>>(emptyList())
    val detentionStudents: StateFlow<List<Student>> = _detentionStudents.asStateFlow()
    
    private val _selectedStudents = MutableStateFlow<Set<String>>(emptySet())
    val selectedStudents: StateFlow<Set<String>> = _selectedStudents.asStateFlow()
    
    init {
        loadStudents()
    }
    
    fun loadStudents() {
        viewModelScope.launch {
            _studentsState.value = UiState.Loading
            repository.getAllStudents()
                .onSuccess { studentList ->
                    _students.value = studentList
                    _detentionStudents.value = studentList.filter { 
                        it.percent < Constants.DETENTION_THRESHOLD 
                    }
                    _studentsState.value = UiState.Success(studentList)
                }
                .onFailure { exception ->
                    _studentsState.value = UiState.Error(exception.message ?: "Failed to load students")
                }
        }
    }
    
    fun toggleStudentSelection(studentId: String) {
        val currentSelection = _selectedStudents.value.toMutableSet()
        if (studentId in currentSelection) {
            currentSelection.remove(studentId)
        } else {
            currentSelection.add(studentId)
        }
        _selectedStudents.value = currentSelection
    }
    
    fun selectAllStudents() {
        _selectedStudents.value = _students.value.mapNotNull { it.id }.toSet()
    }
    
    fun selectAllDetentionStudents() {
        _selectedStudents.value = _detentionStudents.value.mapNotNull { it.id }.toSet()
    }
    
    fun clearSelection() {
        _selectedStudents.value = emptySet()
    }
    
    fun generateAttendanceReport() {
        if (_selectedStudents.value.isEmpty()) {
            _uiState.value = UiState.Error("Please select at least one student")
            return
        }
        
        val selectedStudentsList = _students.value.filter { student ->
            student.id in _selectedStudents.value
        }
        
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.generateAttendancePdf(selectedStudentsList)
                .onSuccess { pdfUrl ->
                    _uiState.value = UiState.Success(pdfUrl)
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Failed to generate attendance report")
                }
        }
    }
    
    fun generateDetentionReport() {
        if (_detentionStudents.value.isEmpty()) {
            _uiState.value = UiState.Error("No students found below ${Constants.DETENTION_THRESHOLD}% attendance")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.generatePercentagePdf(_detentionStudents.value)
                .onSuccess { pdfUrl ->
                    _uiState.value = UiState.Success(pdfUrl)
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Failed to generate detention report")
                }
        }
    }
    
    fun generateSelectedStudentsPercentageReport() {
        if (_selectedStudents.value.isEmpty()) {
            _uiState.value = UiState.Error("Please select at least one student")
            return
        }
        
        val selectedStudentsList = _students.value.filter { student ->
            student.id in _selectedStudents.value
        }
        
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.generatePercentagePdf(selectedStudentsList)
                .onSuccess { pdfUrl ->
                    _uiState.value = UiState.Success(pdfUrl)
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Failed to generate percentage report")
                }
        }
    }
    
    fun getSelectedStudentsCount(): Int {
        return _selectedStudents.value.size
    }
    
    fun getDetentionStudentsCount(): Int {
        return _detentionStudents.value.size
    }
    
    fun clearMessages() {
        _uiState.value = UiState.Idle
    }
}