package com.example.app.presentation.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.app.presentation.ui.screens.*

data class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val bottomNavItems = listOf(
        BottomNavItem(Screen.Home.route, "Home", Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem(Screen.StudentList.route, "Students", Icons.Filled.People, Icons.Outlined.People),
        BottomNavItem(Screen.Attendance.route, "Attendance", Icons.Filled.EventNote, Icons.Outlined.EventNote),
        BottomNavItem(Screen.Reports.route, "Reports", Icons.Filled.Assessment, Icons.Outlined.Assessment)
    )

    Scaffold(
        containerColor = Color.Transparent, // Let the background show through
        bottomBar = {
            NavigationBar(tonalElevation = 8.dp) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { item ->
                    val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        },
                        label = { Text(item.title) },
                        selected = isSelected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        )
                    )
                )
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) { HomeScreen(navController) }
                composable(Screen.StudentList.route) { StudentListScreen(navController) }
                composable(Screen.AddStudent.route) { AddStudentScreen(navController) }
                composable(Screen.EditStudent.route) { backStackEntry ->
                    val studentId = backStackEntry.arguments?.getString("studentId") ?: ""
                    EditStudentScreen(studentId, navController)
                }
                composable(Screen.Attendance.route) { AttendanceScreen(navController) }
                composable(Screen.Reports.route) { ReportsScreen(navController) }
                composable(Screen.PdfViewer.route) { backStackEntry ->
                    val pdfUrl = backStackEntry.arguments?.getString("pdfUrl") ?: ""
                    PdfViewerScreen(pdfUrl, navController)
                }
            }
        }
    }
}