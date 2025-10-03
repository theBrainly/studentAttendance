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

class ReportViewModel(
    private val repository: StudentRepository = StudentRepositoryImpl()
) : ViewModel() {

    private val _studentsState = MutableStateFlow<UiState<List<Student>>>(UiState.Idle)
    val studentsState: StateFlow<UiState<List<Student>>> = _studentsState.asStateFlow()

    private val _uiState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val uiState: StateFlow<UiState<String>> = _uiState.asStateFlow()

    private val _selectedStudents = MutableStateFlow<Set<Student>>(emptySet())
    val selectedStudents: StateFlow<Set<Student>> = _selectedStudents.asStateFlow()

    init {
        loadStudents()
    }

    fun loadStudents() {
        viewModelScope.launch {
            _studentsState.value = UiState.Loading
            repository.getAllStudents()
                .onSuccess { students ->
                    _studentsState.value = UiState.Success(students)
                }
                .onFailure { exception ->
                    _studentsState.value = UiState.Error(exception.message ?: "Unknown error")
                }
        }
    }

    fun toggleStudentSelection(student: Student, isSelected: Boolean) {
        val currentSelection = _selectedStudents.value.toMutableSet()
        if (isSelected) {
            currentSelection.add(student)
        } else {
            currentSelection.remove(student)
        }
        _selectedStudents.value = currentSelection
    }

    fun clearSelection() {
        _selectedStudents.value = emptySet()
    }

    fun generateAttendancePdf() {
        generatePdf { repository.generateAttendancePdf(it) }
    }

    fun generatePercentagePdf() {
        generatePdf { repository.generatePercentagePdf(it) }
    }

    private fun generatePdf(pdfGenerationCall: suspend (List<Student>) -> Result<String>) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            pdfGenerationCall(_selectedStudents.value.toList())
                .onSuccess { pdfUrl ->
                    _uiState.value = UiState.Success(pdfUrl)
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "PDF generation failed")
                }
        }
    }

    fun resetUiState() {
        _uiState.value = UiState.Idle
    }
}