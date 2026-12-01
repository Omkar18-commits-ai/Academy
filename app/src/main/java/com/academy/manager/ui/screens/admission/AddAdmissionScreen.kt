@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.admission

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import com.academy.manager.ui.components.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.academy.manager.ui.components.AppleTopBar as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.data.entity.PlanType
import com.academy.manager.data.entity.ServiceType
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.LocalSession
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.navigation.Routes

@Composable
fun AddAdmissionScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val session = LocalSession.current
    val viewModel: AddAdmissionViewModel = viewModel(factory = appViewModelFactory(container) { AddAdmissionViewModel(it) })
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Admission") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            LinearProgressIndicator(
                progress = { (state.step + 1) / 4f },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Step ${state.step + 1} of 4",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            )

            AnimatedContent(
                targetState = state.step,
                transitionSpec = { (fadeIn(tween(250)) togetherWith fadeOut(tween(150))) },
                modifier = Modifier.weight(1f),
                label = "admissionStep"
            ) { step ->
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    when (step) {
                        0 -> PersonalInfoStep(state, viewModel)
                        1 -> CourseFeeStep(state, viewModel)
                        2 -> ServicesStep(state, viewModel)
                        else -> ReviewStep(state)
                    }
                }
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.step > 0) {
                    OutlinedButton(onClick = { viewModel.previousStep() }, modifier = Modifier.weight(1f)) {
                        Text("Back")
                    }
                }
                if (state.step < 3) {
                    Button(onClick = { viewModel.nextStep() }, modifier = Modifier.weight(1f)) {
                        Text("Next")
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.submit(session) { studentId ->
                                navController.navigate(Routes.studentDetail(studentId)) {
                                    popUpTo(Routes.DASHBOARD)
                                }
                            }
                        },
                        enabled = !state.submitting,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text(if (state.submitting) "Saving..." else "Confirm Admission")
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalInfoStep(state: AdmissionFormState, viewModel: AddAdmissionViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Personal Information", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = state.name,
            onValueChange = { v -> viewModel.update { it.copy(name = v) } },
            label = { Text("Student full name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.phone,
            onValueChange = { v -> viewModel.update { it.copy(phone = v.filter { c -> c.isDigit() }.take(10)) } },
            label = { Text("Phone number") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.email,
            onValueChange = { v -> viewModel.update { it.copy(email = v) } },
            label = { Text("Email (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.guardianName,
            onValueChange = { v -> viewModel.update { it.copy(guardianName = v) } },
            label = { Text("Guardian name (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.guardianPhone,
            onValueChange = { v -> viewModel.update { it.copy(guardianPhone = v.filter { c -> c.isDigit() }.take(10)) } },
            label = { Text("Guardian phone (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.address,
            onValueChange = { v -> viewModel.update { it.copy(address = v) } },
            label = { Text("Address (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CourseFeeStep(state: AdmissionFormState, viewModel: AddAdmissionViewModel) {
    var courseExpanded by remember { mutableStateOf(false) }
    var planExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Course & Fee Plan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        ExposedDropdownMenuBox(expanded = courseExpanded, onExpandedChange = { courseExpanded = it }) {
            OutlinedTextField(
                value = state.course,
                onValueChange = {},
                readOnly = true,
                label = { Text("Course") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable, true)
            )
            androidx.compose.material3.DropdownMenu(expanded = courseExpanded, onDismissRequest = { courseExpanded = false }) {
                viewModel.courses.forEach { course ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(course) },
                        onClick = { viewModel.update { it.copy(course = course) }; courseExpanded = false }
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.batch,
            onValueChange = { v -> viewModel.update { it.copy(batch = v) } },
            label = { Text("Batch (e.g. ${state.course} A (Morning))") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.totalFeeRupees,
            onValueChange = { v -> viewModel.update { it.copy(totalFeeRupees = v.filter { c -> c.isDigit() }) } },
            label = { Text("Total fee (₹)") },
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(expanded = planExpanded, onExpandedChange = { planExpanded = it }) {
            OutlinedTextField(
                value = state.planType.name.replace('_', ' '),
                onValueChange = {},
                readOnly = true,
                label = { Text("Instalment plan") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable, true)
            )
            androidx.compose.material3.DropdownMenu(expanded = planExpanded, onDismissRequest = { planExpanded = false }) {
                PlanType.entries.forEach { plan ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(plan.name.replace('_', ' ')) },
                        onClick = { viewModel.update { it.copy(planType = plan) }; planExpanded = false }
                    )
                }
            }
        }

        if (state.planType == PlanType.CUSTOM) {
            OutlinedTextField(
                value = state.customInstalmentCount.toString(),
                onValueChange = { v -> v.toIntOrNull()?.let { n -> viewModel.update { s -> s.copy(customInstalmentCount = n.coerceIn(1, 24)) } } },
                label = { Text("Number of instalments") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ServicesStep(state: AdmissionFormState, viewModel: AddAdmissionViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Add-on Services", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Optional. Each service adds its own monthly charge to the ledger.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        ServiceType.entries.forEach { type ->
            val selected = type in state.selectedServices
            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = { checked ->
                        viewModel.update { s ->
                            s.copy(selectedServices = if (checked) s.selectedServices + type else s.selectedServices - type)
                        }
                    }
                )
                Text(type.name, modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}

@Composable
private fun ReviewStep(state: AdmissionFormState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Review & Confirm", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ReviewLine("Name", state.name)
                ReviewLine("Phone", state.phone)
                ReviewLine("Course", state.course)
                ReviewLine("Batch", state.batch)
                ReviewLine("Total Fee", "₹${state.totalFeeRupees}")
                ReviewLine("Plan", state.planType.name.replace('_', ' '))
                ReviewLine("Services", if (state.selectedServices.isEmpty()) "None" else state.selectedServices.joinToString { it.name })
            }
        }
    }
}

@Composable
private fun ReviewLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
