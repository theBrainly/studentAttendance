package com.example.app.presentation.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.app.R
import com.example.app.presentation.ui.navigation.Screen
import com.example.app.presentation.viewmodels.StudentListViewModel
import com.example.app.utils.UiState

data class QuickAction(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: StudentListViewModel = viewModel()
) {
    val studentsState by viewModel.uiState.collectAsState()
    val students by viewModel.students.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadStudents()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        MaterialTheme.colorScheme.background
                    ),
                    startY = 0.0f,
                    endY = 1000.0f
                )
            )
    ) {
        // Subtle background illustration
        Icon(
            painter = painterResource(id = R.drawable.ic_launcher_background), // Replace with your classroom vector
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .alpha(0.5f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "IERT Attendance",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Statistics Grid
            when (studentsState) {
                is UiState.Success -> {
                    val totalStudents = students.size
                    val avgAttendance = if (students.isNotEmpty()) {
                        students.map { it.percent }.average()
                    } else 0.0
                    val belowThreshold = students.count { it.percent < 75.0 }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.height(320.dp) // Adjusted height
                    ) {
                        item {
                            CircularStatsCard(
                                title = "Total Students",
                                value = totalStudents.toFloat(),
                                icon = Icons.Default.People,
                                primaryColor = MaterialTheme.colorScheme.primary,
                                isPercentage = false
                            )
                        }
                        item {
                            CircularStatsCard(
                                title = "Avg Attendance",
                                value = avgAttendance.toFloat(),
                                icon = Icons.Default.Assessment,
                                primaryColor = Color(0xFF4CAF50), // Green
                                isPercentage = true
                            )
                        }
                        item {
                            CircularStatsCard(
                                title = "Present Today",
                                value = 0f, // Placeholder
                                icon = Icons.Default.CheckCircle,
                                primaryColor = Color(0xFF2196F3), // Blue
                                isPercentage = false
                            )
                        }
                        item {
                            CircularStatsCard(
                                title = "Below 75%",
                                value = belowThreshold.toFloat(),
                                icon = Icons.Default.Warning,
                                primaryColor = Color(0xFFFF9800), // Orange
                                isPercentage = false
                            )
                        }
                    }
                }
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.height(320.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier.height(320.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Welcome!")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Actions
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            val quickActions = listOf(
                QuickAction("Add Student", Icons.Default.PersonAdd, Screen.AddStudent.route, MaterialTheme.colorScheme.primary),
                QuickAction("Mark Attendance", Icons.Default.EventNote, Screen.Attendance.route, MaterialTheme.colorScheme.secondary),
                QuickAction("View Students", Icons.Default.People, Screen.StudentList.route, MaterialTheme.colorScheme.tertiary),
                QuickAction("Generate Reports", Icons.Default.Assessment, Screen.Reports.route, MaterialTheme.colorScheme.error)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(quickActions) { action ->
                    QuickActionCard(
                        action = action,
                        onClick = { navController.navigate(action.route) }
                    )
                }
            }
        }
    }
}

@Composable
fun CircularStatsCard(
    title: String,
    value: Float,
    icon: ImageVector,
    primaryColor: Color,
    isPercentage: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedValue by animateFloatAsState(targetValue = value, label = "")
    val progress = if (isPercentage) animatedValue / 100f else 1f

    Card(
        modifier = modifier.aspectRatio(1f),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = primaryColor,
                modifier = Modifier.size(32.dp)
            )

            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.size(60.dp),
                    color = primaryColor,
                    strokeWidth = 4.dp,
                    strokeCap = StrokeCap.Round
                )
                CircularProgressIndicator( // Background track
                    progress = 1f,
                    modifier = Modifier.size(60.dp),
                    color = primaryColor.copy(alpha = 0.2f),
                    strokeWidth = 4.dp
                )
                Text(
                    text = if (isPercentage) "${animatedValue.toInt()}%" else "${animatedValue.toInt()}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun QuickActionCard(
    action: QuickAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.aspectRatio(1.2f),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = action.color.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.title,
                tint = action.color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = action.title,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = action.color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
