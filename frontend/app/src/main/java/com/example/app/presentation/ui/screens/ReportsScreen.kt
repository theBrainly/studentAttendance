package com.example.app.presentation.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.app.R
import com.example.app.data.models.Student
import com.example.app.presentation.ui.components.*
import com.example.app.presentation.ui.navigation.Screen
import com.example.app.presentation.viewmodels.ReportViewModel
import com.example.app.utils.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    navController: NavController,
    viewModel: ReportViewModel = viewModel()
) {
    val studentsState by viewModel.studentsState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val selectedStudents by viewModel.selectedStudents.collectAsState()
    var selectedReportType by remember { mutableStateOf("Daily") }

    // Handle PDF generation success
    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            val pdfUrl = (uiState as UiState.Success<String>).data
            if (pdfUrl.isNotEmpty()) {
                navController.navigate(Screen.PdfViewer.createRoute(pdfUrl))
                viewModel.resetUiState()
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            if (selectedStudents.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        when (selectedReportType) {
                            "Daily" -> viewModel.generateAttendancePdf()
                            "Percentage" -> viewModel.generatePercentagePdf()
                            "Detention" -> { /* TODO */ }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Generate Report")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header Banner
            ReportHeader(selectedStudents.size) { viewModel.clearSelection() }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // Report Type Filters
                ReportTypeFilters(selectedReportType) { selectedReportType = it }

                Spacer(modifier = Modifier.height(16.dp))

                // Students List
                when (val state = studentsState) {
                    is UiState.Loading -> LoadingIndicator(message = "Loading students...")
                    is UiState.Success -> {
                        val students = state.data
                        if (students.isEmpty()) {
                            EmptyState(message = "No students available.")
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(students, key = { it.id!! }) { student ->
                                    ReportStudentRow(
                                        student = student,
                                        isSelected = selectedStudents.contains(student),
                                        onSelectionChange = { viewModel.toggleStudentSelection(student, it) },
                                        onPreviewClick = { /* TODO: Implement single student report preview */ }
                                    )
                                }
                            }
                        }
                    }
                    is UiState.Error -> ErrorMessage(message = state.message) { viewModel.loadStudents() }
                    else -> {}
                }
            }
        }

        // Loading state for PDF generation
        if (uiState is UiState.Loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingIndicator(message = "Generating PDF...")
            }
        }
    }
}

@Composable
private fun ReportHeader(selectedCount: Int, onClearSelection: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_launcher_background), // Replace with your chart/graph vector
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.1f),
            modifier = Modifier.fillMaxSize()
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Generate Reports",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$selectedCount student(s) selected",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            if (selectedCount > 0) {
                TextButton(onClick = onClearSelection) {
                    Text("Clear Selection", color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportTypeFilters(selectedType: String, onSelect: (String) -> Unit) {
    val reportTypes = listOf("Daily", "Percentage", "Detention")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        reportTypes.forEach { type ->
            FilterChip(
                selected = selectedType == type,
                onClick = { onSelect(type) },
                label = { Text(type) },
                leadingIcon = {
                    Icon(
                        when (type) {
                            "Daily" -> Icons.Default.EventNote
                            "Percentage" -> Icons.Default.Assessment
                            else -> Icons.Default.Warning
                        },
                        contentDescription = type
                    )
                }
            )
        }
    }
}

@Composable
private fun ReportStudentRow(
    student: Student,
    isSelected: Boolean,
    onSelectionChange: (Boolean) -> Unit,
    onPreviewClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = isSelected, onCheckedChange = onSelectionChange)
            Spacer(modifier = Modifier.width(12.dp))
            StudentAvatar(
                name = student.name,
                size = 40.dp,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = student.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(text = "Roll No: ${student.rollno}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onPreviewClick) {
                Icon(Icons.Default.Article, contentDescription = "Preview Report", tint = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
