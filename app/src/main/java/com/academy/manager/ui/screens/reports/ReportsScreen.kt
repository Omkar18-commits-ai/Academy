@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Refresh
import com.academy.manager.ui.components.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.academy.manager.ui.components.AppleTab as Tab
import com.academy.manager.ui.components.TabContent
import com.academy.manager.ui.components.AppleTabRow as TabRow
import androidx.compose.material3.Text
import com.academy.manager.ui.components.AppleTopBar as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.session.RoleGates
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.LocalSession
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.components.SimpleBarChart
import com.academy.manager.ui.components.SimpleLineChart
import com.academy.manager.util.Money

private val REPORT_TABS = listOf("Collections", "Outstanding", "Overdue", "Attendance")

@Composable
fun ReportsScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val session = LocalSession.current
    val viewModel: ReportsViewModel = viewModel(factory = appViewModelFactory(container) { ReportsViewModel(it) })
    val state by viewModel.state.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                REPORT_TABS.forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
                }
            }

            if (state.loading) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                TabContent(tab) { t ->
                    Column {
                        when (t) {
                            0 -> CollectionsReport(state)
                            1 -> OutstandingReport(state)
                            2 -> OverdueReport(state)
                            else -> AttendanceReport(state)
                        }
                    }
                }

                if (tab == 1 && session != null && RoleGates.canSeeDiscountsAndRefundsReport(session.role)) {
                    DiscountsRefundsCallout()
                }
            }
        }
    }
}

@Composable
private fun CollectionsReport(state: ReportsUiState) {
    Text("Collections — last 30 days", style = MaterialTheme.typography.titleLarge)
    Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            SimpleLineChart(
                points = state.collections.map { it.amountPaise / 100f },
                labels = state.collections.map { it.dayLabel }
            )
            Text(
                "Total: ${Money.format(state.collections.sumOf { it.amountPaise })}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun OutstandingReport(state: ReportsUiState) {
    Text("Outstanding by Batch", style = MaterialTheme.typography.titleLarge)
    Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            SimpleBarChart(
                entries = state.outstandingByBatch.map { it.batch to it.outstandingPaise / 100f },
                valueFormatter = { "₹${it.toInt()}" }
            )
        }
    }
}

@Composable
private fun OverdueReport(state: ReportsUiState) {
    Text("Overdue List (${state.overdue.size})", style = MaterialTheme.typography.titleLarge)
    Column(modifier = Modifier.padding(top = 12.dp)) {
        state.overdue.take(30).forEach { row ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(row.name, style = MaterialTheme.typography.titleMedium)
                    Text("${Money.format(row.outstandingPaise)} · ${row.daysOverdue} days overdue", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun AttendanceReport(state: ReportsUiState) {
    val s = state.attendanceSummary
    Text("Today's Attendance Summary", style = MaterialTheme.typography.titleLarge)
    Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            SimpleBarChart(
                entries = listOf(
                    "Present" to s.present.toFloat(),
                    "Late" to s.late.toFloat(),
                    "Absent" to s.absent.toFloat(),
                    "Unmarked" to s.unmarked.toFloat()
                )
            )
            Text("Present rate: ${s.presentPct}% of marked students", modifier = Modifier.padding(top = 8.dp))
            Text("${s.totalActive} active students total", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DiscountsRefundsCallout() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Discounts & Refunds (Owner only)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Discount and refund totals are visible to the Owner role to keep sensitive concession decisions restricted — see each student's Fees & Ledger tab for individual adjustment history.",
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
