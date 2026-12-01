@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.attendance

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import com.academy.manager.ui.components.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.academy.manager.ui.components.AppleTopBar as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.data.entity.AttendanceMark
import com.academy.manager.session.RoleGates
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.LocalSession
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.components.InitialsAvatar
import com.academy.manager.util.DateUtil

@Composable
fun AttendanceScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val session = LocalSession.current
    val viewModel: AttendanceViewModel = viewModel(factory = appViewModelFactory(container) { AttendanceViewModel(it) })

    val batches by viewModel.batches.collectAsState()
    val selectedBatch by viewModel.selectedBatch.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val students by viewModel.studentsInBatch.collectAsState()
    val marks by viewModel.marksForDate.collectAsState()

    LaunchedEffect(batches) {
        if (selectedBatch == null && batches.isNotEmpty()) viewModel.selectBatch(batches.first())
    }

    val canMark = session != null && RoleGates.canMarkAttendance(session.role)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.selectDate(selectedDate - 1) }) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous day")
                }
                Text(DateUtil.format(selectedDate), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = { viewModel.selectDate((selectedDate + 1).coerceAtMost(DateUtil.today())) }
                ) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next day")
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(batches, key = { it }) { batch ->
                    FilterChip(
                        selected = selectedBatch == batch,
                        onClick = { viewModel.selectBatch(batch) },
                        label = { Text(batch) }
                    )
                }
            }

            if (!canMark) {
                Text(
                    "You have view-only access to attendance.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(students, key = { it.id }) { student ->
                    val mark = marks[student.id]
                    AttendanceRow(
                        name = student.name,
                        colorArgb = student.avatarColorArgb,
                        mark = mark,
                        enabled = canMark,
                        onTap = { viewModel.cycleMark(student.id, mark, session) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AttendanceRow(
    name: String,
    colorArgb: Long,
    mark: AttendanceMark?,
    enabled: Boolean,
    onTap: () -> Unit
) {
    var pressed by remember { androidx.compose.runtime.mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "attendanceTapScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(enabled = enabled) {
                pressed = true
                onTap()
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InitialsAvatar(name = name, colorArgb = colorArgb)
            Text(name, modifier = Modifier.weight(1f).padding(start = 12.dp), style = MaterialTheme.typography.titleMedium)
            MarkChip(mark)
        }
    }

    LaunchedEffect(pressed) {
        if (pressed) {
            kotlinx.coroutines.delay(120)
            pressed = false
        }
    }
}

@Composable
private fun MarkChip(mark: AttendanceMark?) {
    val (label, color) = when (mark) {
        AttendanceMark.PRESENT -> "Present" to Color(0xFF34C759)
        AttendanceMark.LATE -> "Late" to Color(0xFFFF9500)
        AttendanceMark.ABSENT -> "Absent" to Color(0xFFFF3B30)
        null -> "—" to Color(0xFF8E8E93)
    }
    Text(
        text = label,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(color, shape = androidx.compose.foundation.shape.RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}
