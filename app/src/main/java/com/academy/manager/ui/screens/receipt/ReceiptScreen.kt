@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.academy.manager.ui.screens.receipt

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import com.academy.manager.ui.components.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.academy.manager.ui.components.AppleTopBar as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.util.DateUtil
import com.academy.manager.util.Money

@Composable
fun ReceiptScreen(paymentId: Long, navController: NavHostController) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val viewModel: ReceiptViewModel = viewModel(factory = appViewModelFactory(container) { ReceiptViewModel(it, paymentId) })
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Receipt") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBackIos, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, state.shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share receipt"))
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val payment = state.payment
            val student = state.student
            if (payment == null || student == null) {
                Text("Loading receipt...")
                return@Column
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.isReversed) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("ACADEMY MANAGER", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text("Payment Receipt", style = MaterialTheme.typography.bodyLarge)
                    if (state.isReversed) {
                        Text("REVERSED / VOIDED", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    }

                    Text(
                        Money.format(payment.amountPaise),
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    ReceiptLine("Receipt #", payment.id.toString())
                    ReceiptLine("Date", DateUtil.format(payment.dateEpochDay))
                    ReceiptLine("Student", student.name)
                    ReceiptLine("Course / Batch", "${student.course} / ${student.batch}")
                    ReceiptLine("Mode", payment.mode.name)
                    if (payment.note.isNotBlank()) ReceiptLine("Note", payment.note)
                }
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, state.shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share receipt"))
                },
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("Share Receipt")
            }
        }
    }
}

@Composable
private fun ReceiptLine(label: String, value: String) {
    Text("$label: $value", style = MaterialTheme.typography.bodyMedium)
}
