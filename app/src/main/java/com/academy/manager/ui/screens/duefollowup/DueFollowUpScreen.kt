@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.duefollowup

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
import com.academy.manager.ui.components.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.academy.manager.ui.components.AppleTab as Tab
import com.academy.manager.ui.components.TabContent
import com.academy.manager.ui.components.AppleTabRow as TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.academy.manager.ui.components.AppleTopBar as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.data.entity.PromiseToPay
import com.academy.manager.data.repository.OverdueStudentRow
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.navigation.Routes
import com.academy.manager.util.DateUtil
import com.academy.manager.util.Money

@Composable
fun DueFollowUpScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val viewModel: DueFollowUpViewModel = viewModel(factory = appViewModelFactory(container) { DueFollowUpViewModel(it) })
    val overdue by viewModel.overdue.collectAsState()
    val promises by viewModel.openPromises.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Due / Follow-up") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Overdue (${overdue.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Promises (${promises.size})") })
            }
            TabContent(tab) { t -> if (t == 0) {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(overdue, key = { it.studentId }) { row ->
                        OverdueCard(row) { navController.navigate(Routes.studentDetail(row.studentId)) }
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(promises, key = { it.id }) { promise ->
                        PromiseCard(promise, onResolve = { viewModel.resolvePromise(promise) }) {
                            navController.navigate(Routes.studentDetail(promise.studentId))
                        }
                    }
                }
            } }
        }
    }
}

@Composable
private fun OverdueCard(row: OverdueStudentRow, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(row.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${row.daysOverdue} days overdue", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }
            Text(Money.format(row.outstandingPaise), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PromiseCard(promise: PromiseToPay, onResolve: () -> Unit, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(promise.note, style = MaterialTheme.typography.bodyLarge)
            Text("Promised by ${DateUtil.format(promise.promisedDateEpochDay)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onResolve) { Text("Mark resolved") }
            }
        }
    }
}
