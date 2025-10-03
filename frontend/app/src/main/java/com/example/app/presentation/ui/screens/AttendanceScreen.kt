package com.example.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.app.presentation.ui.components.*
import com.example.app.presentation.viewmodels.AttendanceViewModel
import com.example.app.utils.UiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    navController: NavController,
    viewModel: AttendanceViewModel = viewModel()
) {
    val studentsState by viewModel.studentsState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val attendanceMap by viewModel.attendanceMap.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredStudents by viewModel.filteredStudents.collectAsState()
    
    var showDatePicker by remember { mutableStateOf(false) }
    
    // Handle side effects
    LaunchedEffect(uiState) {
        val currentUiState = uiState
        if (currentUiState is UiState.Success) {
            // Optionally show a success snackbar or message
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Mark Attendance",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            IconButton(onClick = { /* TODO: Implement info/help dialog */ }) {
                Icon(Icons.Default.Info, contentDescription = "Info")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Date Picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Date: ${SimpleDateFormat("dd/MM/yyyy", Locale.US).format(selectedDate)}",
                style = MaterialTheme.typography.titleMedium
            )
            
            Button(onClick = { showDatePicker = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Change Date")
            }
        }
        
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate.time)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = { 
                        showDatePicker = false 
                        datePickerState.selectedDateMillis?.let { viewModel.updateSelectedDate(Date(it)) }
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::searchStudents,
            label = { Text("Search students...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchStudents("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Students List
        val currentStudentsState = studentsState
        when (currentStudentsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator(message = "Loading students...")
                }
            }
            
            is UiState.Success -> {
                if (filteredStudents.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(
                            message = if (searchQuery.isNotEmpty()) {
                                "No students found for '$searchQuery'"
                            } else {
                                "No students to display"
                            }
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredStudents, key = { it.id!! }) { student ->
                            AttendanceCard(
                                student = student,
                                isPresent = attendanceMap[student.id] ?: false,
                                onStatusChange = { isPresent ->
                                    viewModel.updateAttendance(student.id!!, isPresent)
                                }
                            )
                        }
                    }
                }
            }
            
            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorMessage(
                        message = currentStudentsState.message,
                        onRetry = { viewModel.loadStudents() }
                    )
                }
            }
            
            else -> {}
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Submit Button and status
        val currentUiState = uiState
        when (currentUiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            is UiState.Success -> {
                Text(
                    text = currentUiState.data,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
            
            else -> {
                Button(
                    onClick = { viewModel.submitAttendance() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = attendanceMap.isNotEmpty()
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Attendance")
                }
            }
        }
        
        if (currentUiState is UiState.Error) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = currentUiState.message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
