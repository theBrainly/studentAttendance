package com.example.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.models.StudentRequest
import com.example.app.data.repository.StudentRepositoryImpl
import com.example.app.domain.repository.StudentRepository
import com.example.app.utils.Constants
import com.example.app.utils.UiState
import com.example.app.utils.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddStudentFormState(
    val name: String = "",
    val rollNumber: String = "",
    val nameError: String? = null,
    val rollNumberError: String? = null,
    val isFormValid: Boolean = false
)

class AddStudentViewModel(
    private val repository: StudentRepository = StudentRepositoryImpl()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val uiState: StateFlow<UiState<String>> = _uiState.asStateFlow()
    
    private val _formState = MutableStateFlow(AddStudentFormState())
    val formState: StateFlow<AddStudentFormState> = _formState.asStateFlow()
    
    private val _bulkStudents = MutableStateFlow<List<StudentRequest>>(emptyList())
    val bulkStudents: StateFlow<List<StudentRequest>> = _bulkStudents.asStateFlow()
    
    fun updateName(name: String) {
        val nameError = ValidationUtils.getNameErrorMessage(name)
        _formState.value = _formState.value.copy(
            name = name,
            nameError = nameError,
            isFormValid = nameError == null && _formState.value.rollNumberError == null && _formState.value.rollNumber.isNotBlank()
        )
    }
    
    fun updateRollNumber(rollNumber: String) {
        val rollNumberError = ValidationUtils.getRollNumberErrorMessage(rollNumber)
        _formState.value = _formState.value.copy(
            rollNumber = rollNumber,
            rollNumberError = rollNumberError,
            isFormValid = rollNumberError == null && _formState.value.nameError == null && _formState.value.name.isNotBlank()
        )
    }
    
    fun addStudentToList() {
        val currentForm = _formState.value
        if (currentForm.isFormValid) {
            val student = StudentRequest(
                name = currentForm.name.trim(),
                rollno = currentForm.rollNumber.toInt()
            )
            
            // Check for duplicate roll number
            val existingRollNumbers = _bulkStudents.value.map { it.rollno }
            if (student.rollno in existingRollNumbers) {
                _formState.value = currentForm.copy(
                    rollNumberError = "Roll number already added to the list"
                )
                return
            }
            
            _bulkStudents.value = _bulkStudents.value + student
            
            // Clear form
            _formState.value = AddStudentFormState()
        }
    }
    
    fun removeStudentFromList(index: Int) {
        _bulkStudents.value = _bulkStudents.value.toMutableList().apply {
            removeAt(index)
        }
    }
    
    fun clearBulkList() {
        _bulkStudents.value = emptyList()
    }
    
    fun submitStudents() {
        val studentsToAdd = _bulkStudents.value
        if (studentsToAdd.isEmpty()) {
            _uiState.value = UiState.Error("Please add at least one student")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.addStudents(studentsToAdd)
                .onSuccess { message ->
                    _uiState.value = UiState.Success(message)
                    _bulkStudents.value = emptyList()
                    _formState.value = AddStudentFormState()
                }
                .onFailure { exception ->
                    _uiState.value = UiState.Error(exception.message ?: "Failed to add students")
                }
        }
    }
    
    fun clearMessages() {
        _uiState.value = UiState.Idle
    }
}