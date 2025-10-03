package com.example.app.presentation.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.app.data.models.Student
import com.example.app.presentation.ui.components.*
import com.example.app.presentation.ui.navigation.Screen
import com.example.app.presentation.viewmodels.StudentListViewModel
import com.example.app.utils.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen(
    navController: NavController,
    viewModel: StudentListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val filteredStudents by viewModel.filteredStudents.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var studentToDelete by remember { mutableStateOf<Student?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadStudents()
    }

    if (showDeleteDialog && studentToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Student") },
            text = { Text("Are you sure you want to delete ${studentToDelete?.name}? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        studentToDelete?.id?.let(viewModel::deleteStudent)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Students",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AddStudent.route) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Student")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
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
        
        when (val currentUiState = uiState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator(message = "Loading students...")
                }
            }
            is UiState.Success -> {
                if (filteredStudents.isEmpty()) {
                    EmptyState(
                        message = if (searchQuery.isNotEmpty()) "No students found" else "No students added yet",
                        actionText = if (searchQuery.isEmpty()) "Add Student" else null,
                        onAction = if (searchQuery.isEmpty()) { { navController.navigate(Screen.AddStudent.route) } } else null
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredStudents, key = { it.id!! }) { student ->
                            StudentRow(
                                student = student,
                                onEditClick = { student.id?.let { navController.navigate(Screen.EditStudent.createRoute(it)) } },
                                onDeleteClick = {
                                    studentToDelete = student
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
            is UiState.Error -> {
                ErrorMessage(
                    message = currentUiState.message,
                    onRetry = { viewModel.refreshStudents() }
                )
            }
            else -> {}
        }
    }
}

@Composable
fun StudentRow(
    student: Student,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val attendanceColor by animateColorAsState(
        targetValue = when {
            student.percent >= 75.0 -> Color(0xFF4CAF50) // Green
            student.percent >= 50.0 -> Color(0xFFFFC107) // Orange
            else -> Color(0xFFF44336) // Red
        },
        label = "attendanceColor"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditClick),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudentAvatar(name = student.name) // Using the centralized component
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = student.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Roll No: ${student.rollno}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = (student.percent / 100).toFloat(),
                        modifier = Modifier.weight(1f),
                        color = attendanceColor,
                        trackColor = attendanceColor.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${String.format("%.1f", student.percent)}%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = attendanceColor
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Student", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}