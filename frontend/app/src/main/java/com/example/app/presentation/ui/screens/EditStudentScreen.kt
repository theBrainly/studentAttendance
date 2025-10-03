package com.example.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.app.presentation.ui.components.*
import com.example.app.presentation.viewmodels.StudentListViewModel
import com.example.app.utils.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStudentScreen(
    studentId: String,
    navController: NavController,
    viewModel: StudentListViewModel = viewModel()
) {
    val students by viewModel.students.collectAsState()
    val student = remember(students, studentId) {
        students.find { it.id == studentId }
    }
    
    var name by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var rollNumberError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    // Initialize form with student data
    LaunchedEffect(student) {
        student?.let {
            name = it.name
            rollNumber = it.rollno.toString()
        }
    }
    
    // Load students if not already loaded
    LaunchedEffect(Unit) {
        if (students.isEmpty()) {
            viewModel.loadStudents()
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.navigateUp() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Edit Student",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (student == null) {
            // Loading or student not found
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (students.isEmpty()) {
                    LoadingIndicator(message = "Loading student data...")
                } else {
                    ErrorMessage(
                        message = "Student not found",
                        onRetry = { navController.navigateUp() }
                    )
                }
            }
        } else {
            // Student Information Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Student Information",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Name Field
                    CustomTextField(
                        value = name,
                        onValueChange = { 
                            name = it
                            nameError = if (it.isBlank()) "Name cannot be empty" else null
                        },
                        label = "Student Name",
                        isError = nameError != null,
                        errorMessage = nameError
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Roll Number Field
                    CustomTextField(
                        value = rollNumber,
                        onValueChange = { 
                            rollNumber = it
                            rollNumberError = when {
                                it.isBlank() -> "Roll number cannot be empty"
                                it.toIntOrNull() == null -> "Invalid roll number"
                                else -> null
                            }
                        },
                        label = "Roll Number",
                        keyboardType = KeyboardType.Number,
                        isError = rollNumberError != null,
                        errorMessage = rollNumberError
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Attendance Statistics Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Attendance Statistics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AttendanceStatItem(
                            label = "Classes Attended",
                            value = student.attendedClasses.toString(),
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        AttendanceStatItem(
                            label = "Total Classes",
                            value = student.totalClasses.toString(),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        
                        AttendanceStatItem(
                            label = "Percentage",
                            value = "${String.format("%.1f", student.percent)}%",
                            color = when {
                                student.percent >= 80.0 -> MaterialTheme.colorScheme.primary
                                student.percent >= 75.0 -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.error
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Action Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Save Button
                Button(
                    onClick = {
                        student?.let {
                            val updatedStudent = it.copy(
                                name = name,
                                rollno = rollNumber.toInt()
                            )
                            viewModel.updateStudent(updatedStudent)
                            navController.navigateUp()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank() && rollNumber.isNotBlank() && 
                             nameError == null && rollNumberError == null
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Changes")
                }
                
                // Delete Button
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete Student")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Note: Attendance statistics cannot be edited directly. Use the attendance marking feature to update attendance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    
    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Student") },
            text = { 
                Text("Are you sure you want to delete ${student?.name}? This action cannot be undone and will remove all attendance records for this student.") 
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        student?.id?.let { id ->
                            viewModel.deleteStudent(id)
                            navController.navigateUp()
                        }
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AttendanceStatItem(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}