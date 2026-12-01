@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import com.academy.manager.ui.components.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.academy.manager.ui.components.AppleTopBar as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.session.RoleGates
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.LocalSession
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.util.DateUtil

@Composable
fun SettingsScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val session = LocalSession.current
    val context = LocalContext.current
    val viewModel: SettingsViewModel = viewModel(factory = appViewModelFactory(container) { SettingsViewModel(it) })
    val resetting by viewModel.resetting.collectAsState()
    val message by viewModel.message.collectAsState()

    var pendingBackupBytes by remember { mutableStateOf<ByteArray?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val bytes = pendingBackupBytes
        if (uri != null && bytes != null) {
            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
        }
        pendingBackupBytes = null
    }

    LaunchedEffect(message) {
        // Message is surfaced inline below; nothing to do here besides letting recomposition
        // pick up the new value — kept as an explicit effect so future snackbar wiring is easy.
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("About", style = MaterialTheme.typography.titleMedium)
                    Text("Academy Manager v1.0", modifier = Modifier.padding(top = 6.dp))
                    Text(
                        "A fully offline Army Academy coaching institute management app. All data is stored locally on this device — there is no server and no network access.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    session?.let {
                        Text(
                            "Signed in as ${it.displayName} (${it.role.name})",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Backup", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Copies the app's local database to a file you choose (e.g. your Downloads folder), so you can keep a safety copy outside the app.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                    Button(
                        onClick = {
                            viewModel.backupDatabase { bytes ->
                                pendingBackupBytes = bytes
                                createDocumentLauncher.launch("academy_manager_backup_${DateUtil.today()}.db")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Backup Database")
                    }
                }
            }

            if (session != null && RoleGates.canSeeSettingsDangerZone(session.role)) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Danger Zone", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                        Text(
                            "Wipes every student, payment and attendance record, and re-seeds the original 100-student demo dataset. This cannot be undone.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            enabled = !resetting,
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            if (resetting) {
                                CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                                Text("Resetting...")
                            } else {
                                Text("Reset Demo Data")
                            }
                        }
                    }
                }
            }

            message?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset demo data?") },
            text = { Text("This will permanently delete all current students, payments and attendance, replacing them with a fresh 100-student demo dataset.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetDemoData(session)
                    showResetConfirm = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
