package com.example.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ViewKanban
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.Task

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun AppNavigation(viewModel: TaskViewModel) {
    var loggedInUser by remember { mutableStateOf<String?>(null) }
    
    if (loggedInUser == null) {
        LoginScreen(
            onLoginSuccess = { username ->
                loggedInUser = username
            }
        )
        return
    }

    val navController = rememberNavController()

    val screens = mutableListOf(
        Screen.Dashboard,
        Screen.Kanban,
        Screen.CrossDept,
        Screen.ReviewLane
    )
    
    if (loggedInUser?.lowercase() == "admin") {
        screens.add(Screen.UserManagement)
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF3EDF7),
                contentColor = Color(0xFF1D192B),
                tonalElevation = 0.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                screens.forEach { screen ->
                    val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                        selected = isSelected,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1D192B),
                            selectedTextColor = Color(0xFF1D192B),
                            indicatorColor = Color(0xFFE8DEF8),
                            unselectedIconColor = Color(0xFF1D192B).copy(alpha = 0.6f),
                            unselectedTextColor = Color(0xFF1D192B).copy(alpha = 0.6f)
                        ),
                        onClick = {
                            navController.navigate(screen.route) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                // on the back stack as users select items
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination when
                                // reselecting the same item
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
                                restoreState = true
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            if (currentRoute != Screen.CreateTask.route) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.CreateTask.route) },
                    containerColor = Color(0xFF6750A4),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Create Task", modifier = Modifier.size(32.dp))
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(viewModel)
            }
            composable(Screen.Kanban.route) {
                KanbanScreen(viewModel)
            }
            composable(Screen.CrossDept.route) {
                CrossDeptScreen(viewModel)
            }
            composable(Screen.ReviewLane.route) {
                ReviewLaneScreen(viewModel)
            }
            composable(Screen.UserManagement.route) {
                UserManagementScreen()
            }
            composable(Screen.CreateTask.route) {
                CreateTaskScreen(
                    onTaskCreated = { task ->
                        viewModel.addTask(task)
                        navController.popBackStack()
                    },
                    onCancel = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : Screen("dashboard", "Home", Icons.Filled.Dashboard)
    object Kanban : Screen("kanban", "Kanban", Icons.Filled.ViewKanban)
    object CrossDept : Screen("cross_dept", "Cross-Dept", Icons.Filled.Hub)
    object ReviewLane : Screen("review_lane", "Review", Icons.Filled.Checklist)
    object UserManagement : Screen("users", "Users", Icons.Filled.People)
    object CreateTask : Screen("create_task", "Create Task", Icons.Filled.Add)
}

