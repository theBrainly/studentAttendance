package com.example.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.models.Student
import com.example.app.data.repository.StudentRepositoryImpl
import com.example.app.domain.repository.StudentRepository
import com.example.app.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudentListViewModel(
    private val repository: StudentRepository = StudentRepositoryImpl()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<UiState<List<Student>>>(UiState.Idle)
    val uiState: StateFlow<UiState<List<Student>>> = _uiState.asStateFlow()
    
    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _filteredStudents = MutableStateFlow<List<Student>>(emptyList())
    val filteredStudents: StateFlow<List<Student>> = _filteredStudents.asStateFlow()
    
    init {
        loadStudents()
    }
    
    fun loadStudents() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getAllStudents()
                .onSuccess { studentList ->
                    _students.value = studentList
                    _filteredStudents.value = studentList
                    _uiState.value = UiState.Success(studentList)
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Unknown error occurred")
                }
        }
    }
    
    fun searchStudents(query: String) {
        _searchQuery.value = query
        val filtered = if (query.isBlank()) {
            _students.value
        } else {
            _students.value.filter { student ->
                student.name.contains(query, ignoreCase = true) ||
                student.rollno.toString().contains(query)
            }
        }
        _filteredStudents.value = filtered
    }
    
    fun updateStudent(student: Student) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.updateStudent(student)
                .onSuccess {
                    loadStudents() // Reload the list to reflect changes
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Failed to update student")
                }
        }
    }

    fun deleteStudent(studentId: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.deleteStudents(listOf(studentId))
                .onSuccess {
                    loadStudents() // Reload the list
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Failed to delete student")
                }
        }
    }
    
    fun deleteMultipleStudents(studentIds: List<String>) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.deleteStudents(studentIds)
                .onSuccess {
                    loadStudents() // Reload the list
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Failed to delete students")
                }
        }
    }
    
    fun refreshStudents() {
        loadStudents()
    }
}