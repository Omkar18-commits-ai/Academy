package com.academy.manager.ui.screens.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.session.RoleGates
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.LocalSession
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.components.IconTile
import com.academy.manager.ui.components.pressScale
import com.academy.manager.ui.components.springEntrance
import com.academy.manager.ui.navigation.Routes
import com.academy.manager.ui.theme.AppleBlue
import com.academy.manager.ui.theme.AppleGray
import com.academy.manager.ui.theme.AppleGreen
import com.academy.manager.ui.theme.AppleIndigo
import com.academy.manager.ui.theme.AppleOrange
import com.academy.manager.ui.theme.ApplePink
import com.academy.manager.ui.theme.AppleRed
import com.academy.manager.ui.theme.AppleTeal
import com.academy.manager.util.Money
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class QuickAction(val label: String, val icon: ImageVector, val tint: Color, val route: String)

private data class Stat(
    val title: String,
    val target: Long,
    val format: (Long) -> String,
    val subtitle: String?,
    val icon: ImageVector,
    val tint: Color
)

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
        if (role != null && RoleGates.canSeeStudents(role)) add(QuickAction("Students", Icons.Filled.Groups, AppleBlue, Routes.STUDENTS_LIST))
        if (role != null && RoleGates.canSeeAdmissions(role)) add(QuickAction("Add Admission", Icons.Filled.PersonAdd, AppleGreen, Routes.ADD_ADMISSION))
        if (role != null && RoleGates.canSeeAttendance(role)) add(QuickAction("Attendance", Icons.Filled.Assignment, AppleOrange, Routes.ATTENDANCE))
        if (role != null && RoleGates.canSeeDueFollowUp(role)) add(QuickAction("Due / Follow-up", Icons.AutoMirrored.Filled.EventNote, AppleRed, Routes.DUE_FOLLOW_UP))
        if (role != null && RoleGates.canSeeReports(role)) add(QuickAction("Reports", Icons.Filled.BarChart, AppleIndigo, Routes.REPORTS))
        add(QuickAction("Settings", Icons.Filled.Settings, AppleGray, Routes.SETTINGS))
    }

    val stats = buildList {
        add(Stat("Students", state.totalStudents.toLong(), { it.toString() }, "${state.activeStudents} active", Icons.Filled.Groups, AppleBlue))
        if (role != null && RoleGates.canSeeFullFinancials(role)) {
            add(Stat("Collected today", state.todaysCollectionsPaise, { "₹" + Money.formatCompact(it) }, Money.format(state.todaysCollectionsPaise), Icons.Filled.CurrencyRupee, AppleGreen))
        }
        if (role != null && RoleGates.canSeeDueFollowUp(role)) {
            add(Stat("Overdue", state.overdueCount.toLong(), { it.toString() }, "students", Icons.Filled.WarningAmber, AppleOrange))
        }
        add(Stat("Attendance", state.todaysAttendancePct.toLong(), { "$it%" }, "present today", Icons.Filled.TaskAlt, AppleTeal))
    }

    val now = remember { LocalDateTime.now() }
    val greeting = when (now.hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
    val dateLine = remember { now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())).uppercase() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp)
    ) {
        // ----- Large-title header -----
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.springEntrance(0)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        dateLine,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(greeting, style = MaterialTheme.typography.displaySmall)
                }
                IconButton(onClick = {
                    coroutineScope.launch {
                        container.sessionManager.logOut()
                        navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Log out", tint = MaterialTheme.colorScheme.primary)
                }
            }
            session?.let {
                Text(
                    it.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp, bottom = 20.dp).springEntrance(1)
                )
            }
        }

        // ----- Stat tiles, two per row -----
        val rows = stats.chunked(2)
        rows.forEachIndexed { rowIndex, rowStats ->
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                    rowStats.forEachIndexed { i, stat ->
                        StatTile(stat, Modifier.weight(1f).springEntrance(2 + rowIndex * 2 + i))
                    }
                    if (rowStats.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // ----- Grouped quick-actions list -----
        item {
            Text(
                "QUICK ACTIONS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp).springEntrance(6)
            )
        }
        itemsIndexed(actions) { index, action ->
            val first = index == 0
            val last = index == actions.lastIndex
            val shape = RoundedCornerShape(
                topStart = if (first) 14.dp else 0.dp, topEnd = if (first) 14.dp else 0.dp,
                bottomStart = if (last) 14.dp else 0.dp, bottomEnd = if (last) 14.dp else 0.dp
            )
            ActionRow(action, shape, showDivider = !last, modifier = Modifier.springEntrance(7 + index)) {
                navController.navigate(action.route)
            }
        }
    }
}

/** Counts from the previous value up to [target] with an ease-out curve. */
@Composable
private fun rememberCountUp(target: Long): Long {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(target) {
        anim.animateTo(target.toFloat(), tween(1100, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)))
    }
    return anim.value.toLong()
}

@Composable
private fun StatTile(stat: Stat, modifier: Modifier = Modifier) {
    val shown = rememberCountUp(stat.target)
    Surface(
        modifier = modifier.height(132.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(stat.icon, stat.tint, size = 28.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    stat.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = stat.tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                stat.format(shown),
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                stat.subtitle ?: " ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionRow(
    action: QuickAction,
    shape: RoundedCornerShape,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth().pressScale(interaction, 0.98f)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                IconTile(action.icon, action.tint)
                Text(
                    action.label,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f).padding(start = 14.dp)
                )
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (showDivider) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 60.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}
