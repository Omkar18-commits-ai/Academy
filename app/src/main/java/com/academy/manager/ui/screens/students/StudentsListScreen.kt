@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.students

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Search
import com.academy.manager.ui.components.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.academy.manager.ui.components.AppleTopBar as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.data.entity.Student
import com.academy.manager.data.entity.StudentStatus
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.components.InitialsAvatar
import com.academy.manager.ui.navigation.Routes
import com.academy.manager.util.DateUtil

@Composable
fun StudentsListScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val viewModel: StudentsListViewModel = viewModel(factory = appViewModelFactory(container) { StudentsListViewModel(it) })

    val query by viewModel.query.collectAsState()
    val batchFilter by viewModel.batchFilter.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()
    val batches by viewModel.batches.collectAsState()
    val students by viewModel.students.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Students (${students.size})") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Search by name or phone") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = statusFilter == StudentStatus.ACTIVE.name,
                    onClick = {
                        viewModel.onStatusFilterChange(if (statusFilter == StudentStatus.ACTIVE.name) "" else StudentStatus.ACTIVE.name)
                    },
                    label = { Text("Active") }
                )
                FilterChip(
                    selected = statusFilter == StudentStatus.INACTIVE.name,
                    onClick = {
                        viewModel.onStatusFilterChange(if (statusFilter == StudentStatus.INACTIVE.name) "" else StudentStatus.INACTIVE.name)
                    },
                    label = { Text("Inactive") }
                )
                FilterChip(
                    selected = statusFilter == StudentStatus.COMPLETED.name,
                    onClick = {
                        viewModel.onStatusFilterChange(if (statusFilter == StudentStatus.COMPLETED.name) "" else StudentStatus.COMPLETED.name)
                    },
                    label = { Text("Completed") }
                )
            }

            if (batches.isNotEmpty()) {
                LazyRowBatches(batches = batches, selected = batchFilter, onSelect = viewModel::onBatchFilterChange)
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(students, key = { it.id }) { student ->
                    StudentRow(student) { navController.navigate(Routes.studentDetail(student.id)) }
                }
            }
        }
    }
}

@Composable
private fun LazyRowBatches(batches: List<String>, selected: String, onSelect: (String) -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(batches, key = { it }) { batch ->
            FilterChip(
                selected = selected == batch,
                onClick = { onSelect(if (selected == batch) "" else batch) },
                label = { Text(batch) }
            )
        }
    }
}

@Composable
private fun StudentRow(student: Student, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InitialsAvatar(name = student.name, colorArgb = student.avatarColorArgb)
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(text = student.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${student.course} · ${student.batch}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Admitted ${DateUtil.format(student.admissionDateEpochDay)} · ${student.status.name.lowercase().replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
