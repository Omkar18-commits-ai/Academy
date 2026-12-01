@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.session.RoleGates
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.LocalSession
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.components.StatCard
import com.academy.manager.ui.navigation.Routes
import com.academy.manager.util.Money
import kotlinx.coroutines.launch

private data class QuickAction(val label: String, val icon: ImageVector, val route: String)

@Composable
fun DashboardScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val session = LocalSession.current
    val viewModel: DashboardViewModel = viewModel(factory = appViewModelFactory(container) { DashboardViewModel(it) })
    val state by viewModel.state.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) { viewModel.refresh() }

    val role = session?.role

    val actions = buildList {
        if (role != null && RoleGates.canSeeStudents(role)) add(QuickAction("Students", Icons.Filled.Groups, Routes.STUDENTS_LIST))
        if (role != null && RoleGates.canSeeAdmissions(role)) add(QuickAction("Add Admission", Icons.Filled.PersonAdd, Routes.ADD_ADMISSION))
        if (role != null && RoleGates.canSeeAttendance(role)) add(QuickAction("Attendance", Icons.Filled.Assignment, Routes.ATTENDANCE))
        if (role != null && RoleGates.canSeeDueFollowUp(role)) add(QuickAction("Due / Follow-up", Icons.Filled.EventNote, Routes.DUE_FOLLOW_UP))
        if (role != null && RoleGates.canSeeReports(role)) add(QuickAction("Reports", Icons.Filled.BarChart, Routes.REPORTS))
        add(QuickAction("Settings", Icons.Filled.Settings, Routes.SETTINGS))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Academy Manager") },
                actions = {
                    IconButton(onClick = {
                        coroutineScope.launch {
                            container.sessionManager.logOut()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }) {
                        Icon(Icons.Filled.Logout, contentDescription = "Log out")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            session?.let {
                Text(
                    text = "Welcome, ${it.displayName}",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Role: ${it.role.name.replace('_', ' ')}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            val cards = buildList {
                add(Triple("Total Students", state.totalStudents.toString(), "${state.activeStudents} active"))
                if (role != null && RoleGates.canSeeFullFinancials(role)) {
                    add(Triple("Today's Collections", Money.format(state.todaysCollectionsPaise), null))
                }
                if (role != null && RoleGates.canSeeDueFollowUp(role)) {
                    add(Triple("Overdue Students", state.overdueCount.toString(), null))
                }
                add(Triple("Today's Attendance", "${state.todaysAttendancePct}%", "present rate"))
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                itemsIndexed(cards) { index, (title, value, subtitle) ->
                    StaggeredEntrance(index) {
                        StatCard(title = title, value = value, subtitle = subtitle)
                    }
                }
            }

            Text(
                text = "Quick actions",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(actions) { action ->
                    QuickActionCard(action) { navController.navigate(action.route) }
                }
            }
        }
    }
}

@Composable
private fun StaggeredEntrance(index: Int, content: @Composable () -> Unit) {
    var visible by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * 60L)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(300)) + slideInVertically(animationSpec = tween(300)) { it / 3 }
    ) {
        content()
    }
}

@Composable
private fun QuickActionCard(action: QuickAction, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(action.icon, contentDescription = action.label, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(top = 6.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
