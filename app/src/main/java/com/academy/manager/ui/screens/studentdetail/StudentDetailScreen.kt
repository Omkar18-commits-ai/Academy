@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.studentdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Payments
import com.academy.manager.ui.components.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.data.entity.AttendanceMark
import com.academy.manager.data.entity.AuditLog
import com.academy.manager.data.entity.Payment
import com.academy.manager.data.entity.StudentService
import com.academy.manager.data.repository.ChargeWithStatus
import com.academy.manager.session.RoleGates
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.LocalSession
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.components.InitialsAvatar
import com.academy.manager.ui.navigation.Routes
import com.academy.manager.util.DateUtil
import com.academy.manager.util.Money

private val TAB_TITLES = listOf("Profile", "Fees & Ledger", "Payments", "Attendance", "Services", "History")

@Composable
fun StudentDetailScreen(studentId: Long, navController: NavHostController) {
    val container = LocalAppContainer.current
    val session = LocalSession.current
    val viewModel: StudentDetailViewModel = viewModel(
        factory = appViewModelFactory(container) { StudentDetailViewModel(it, studentId) }
    )

    val student by viewModel.student.collectAsState()
    val outstanding by viewModel.outstandingBalance.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(student?.name ?: "Student") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            if (session != null && RoleGates.canRecordPayments(session.role) && outstanding > 0) {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(Routes.recordPayment(studentId)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = androidx.compose.foundation.shape.CircleShape,
                    icon = { Icon(Icons.Filled.Payments, contentDescription = null) },
                    text = { Text("Record Payment") }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    student?.let { InitialsAvatar(name = it.name, colorArgb = it.avatarColorArgb, size = 56.dp) }
                    Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                        Text(
                            text = "Outstanding Balance",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = Money.format(outstanding),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                TAB_TITLES.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            TabContent(selectedTab) { t ->
                when (t) {
                    0 -> ProfileTab(viewModel)
                    1 -> LedgerTab(viewModel)
                    2 -> PaymentsTab(viewModel, navController)
                    3 -> AttendanceTab(viewModel)
                    4 -> ServicesTab(viewModel)
                    5 -> HistoryTab(viewModel)
                }
            }
        }
    }
}

@Composable
private fun ProfileTab(viewModel: StudentDetailViewModel) {
    val student by viewModel.student.collectAsState()
    val s = student ?: return
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { InfoRow("Course", s.course) }
        item { InfoRow("Batch", s.batch) }
        item { InfoRow("Status", s.status.name) }
        item { InfoRow("Admission Date", DateUtil.format(s.admissionDateEpochDay)) }
        item { InfoRow("Phone", s.phone) }
        item { InfoRow("Email", s.email) }
        item { InfoRow("Guardian", s.guardianName) }
        item { InfoRow("Guardian Phone", s.guardianPhone) }
        item { InfoRow("Address", s.address) }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(2f))
        }
    }
}

@Composable
private fun LedgerTab(viewModel: StudentDetailViewModel) {
    val charges by viewModel.charges.collectAsState()
    val session = LocalSession.current
    var showDiscountDialog by rememberSaveable { mutableStateOf(false) }
    var showPromiseDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (session != null && (RoleGates.canApplyAdjustments(session.role) || RoleGates.canSeeDueFollowUp(session.role))) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (RoleGates.canApplyAdjustments(session.role)) {
                        androidx.compose.material3.OutlinedButton(onClick = { showDiscountDialog = true }) {
                            Text("Apply Discount")
                        }
                    }
                    androidx.compose.material3.OutlinedButton(onClick = { showPromiseDialog = true }) {
                        Text("Log Promise to Pay")
                    }
                }
            }
        }
        items(charges, key = { it.charge.id }) { cws -> ChargeCard(cws) }
    }

    if (showDiscountDialog) {
        var amount by rememberSaveable { mutableStateOf("") }
        var reason by rememberSaveable { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDiscountDialog = false },
            title = { Text("Apply discount") },
            text = {
                Column {
                    androidx.compose.material3.OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (₹)") }, singleLine = true)
                    androidx.compose.material3.OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") }, singleLine = true, modifier = Modifier.padding(top = 8.dp))
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    val paise = (amount.toDoubleOrNull() ?: 0.0) * 100
                    if (paise > 0) viewModel.applyAdjustment(paise.toLong(), reason.ifBlank { "Discount" }, session)
                    showDiscountDialog = false
                }) { Text("Apply") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showDiscountDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showPromiseDialog) {
        var note by rememberSaveable { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPromiseDialog = false },
            title = { Text("Log promise to pay") },
            text = {
                androidx.compose.material3.OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") })
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.logPromise(note.ifBlank { "Promised to pay soon" }, DateUtil.toEpochDay(java.time.LocalDate.now().plusDays(7)), session)
                    showPromiseDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showPromiseDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ChargeCard(cws: ChargeWithStatus) {
    val color = when {
        cws.isFullyPaid -> MaterialTheme.colorScheme.primary
        cws.isOverdue -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(cws.charge.description, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(Money.format(cws.charge.amountPaise), style = MaterialTheme.typography.titleMedium)
            }
            Text("Due ${DateUtil.format(cws.charge.dueDateEpochDay)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = when {
                    cws.isFullyPaid -> "Fully paid"
                    cws.isOverdue -> "Overdue — ${Money.format(cws.outstandingPaise)} outstanding"
                    else -> "${Money.format(cws.outstandingPaise)} outstanding"
                },
                style = MaterialTheme.typography.labelLarge,
                color = color
            )
        }
    }
}

@Composable
private fun PaymentsTab(viewModel: StudentDetailViewModel, navController: NavHostController) {
    val payments by viewModel.payments.collectAsState()
    val reversedIds by viewModel.reversedPaymentIds.collectAsState()
    val session = LocalSession.current
    var reversingPaymentId by rememberSaveable { mutableStateOf<Long?>(null) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(payments, key = { it.id }) { payment ->
            PaymentCard(
                payment = payment,
                isReversed = payment.id in reversedIds,
                canReverse = session != null && RoleGates.canReversePayments(session.role) && payment.id !in reversedIds,
                onClick = { navController.navigate(Routes.receipt(payment.id)) },
                onReverseClick = { reversingPaymentId = payment.id }
            )
        }
    }

    val targetId = reversingPaymentId
    if (targetId != null) {
        var reason by rememberSaveable { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { reversingPaymentId = null },
            title = { Text("Reverse payment") },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason") },
                    singleLine = true
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.reversePayment(targetId, reason.ifBlank { "Reversed by staff" }, session)
                    reversingPaymentId = null
                }) { Text("Confirm reversal") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { reversingPaymentId = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PaymentCard(
    payment: Payment,
    isReversed: Boolean,
    canReverse: Boolean,
    onClick: () -> Unit,
    onReverseClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isReversed) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(Money.format(payment.amountPaise), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${payment.mode} · ${DateUtil.format(payment.dateEpochDay)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (isReversed) Text("REVERSED", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("View receipt ›", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                if (canReverse) {
                    androidx.compose.material3.TextButton(onClick = onReverseClick) {
                        Text("Reverse", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceTab(viewModel: StudentDetailViewModel) {
    val records by viewModel.attendance.collectAsState()
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(records, key = { it.id }) { record ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(DateUtil.format(record.dateEpochDay), modifier = Modifier.weight(1f))
                    AttendanceBadge(record.mark)
                }
            }
        }
    }
}

@Composable
fun AttendanceBadge(mark: AttendanceMark?) {
    val (label, color) = when (mark) {
        AttendanceMark.PRESENT -> "Present" to MaterialTheme.colorScheme.primary
        AttendanceMark.LATE -> "Late" to androidx.compose.ui.graphics.Color(0xFFFF9500)
        AttendanceMark.ABSENT -> "Absent" to MaterialTheme.colorScheme.error
        null -> "—" to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(label, color = color, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
}

@Composable
private fun ServicesTab(viewModel: StudentDetailViewModel) {
    val services by viewModel.services.collectAsState()
    if (services.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No add-on services for this student.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(services, key = { it.id }) { service -> ServiceCard(service) }
    }
}

@Composable
private fun ServiceCard(service: StudentService) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(service.type.name, style = MaterialTheme.typography.titleMedium)
                Text("Since ${DateUtil.format(service.startedOnEpochDay)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(Money.format(service.monthlyAmountPaise) + "/mo", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun HistoryTab(viewModel: StudentDetailViewModel) {
    val logs by viewModel.auditLogs.collectAsState()
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(logs, key = { it.id }) { log -> AuditLogRow(log) }
    }
}

@Composable
private fun AuditLogRow(log: AuditLog) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(log.description, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${log.action.name.replace('_', ' ')} · ${log.performedByRole.name}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
