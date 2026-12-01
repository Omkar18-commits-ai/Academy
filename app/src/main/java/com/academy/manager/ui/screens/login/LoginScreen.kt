package com.academy.manager.ui.screens.login

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.academy.manager.data.entity.User
import com.academy.manager.data.entity.UserRole
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.appViewModelFactory
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    val container = LocalAppContainer.current
    val viewModel: LoginViewModel = viewModel(factory = appViewModelFactory(container) { LoginViewModel(it) })
    val users by viewModel.demoUsers.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Academy Manager",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Choose a demo account to sign in",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 28.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(users, key = { it.id }) { user ->
                LoginUserCard(user = user, onClick = { viewModel.logIn(user, onLoggedIn) })
            }
        }
    }
}

@Composable
private fun LoginUserCard(user: User, onClick: () -> Unit) {
    val scale = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale.value)
            .clickable {
                coroutineScope.launch {
                    scale.animateTo(0.95f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
                onClick()
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = iconFor(user.role),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.height(32.dp)
            )
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(text = user.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(text = roleLabel(user.role), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun iconFor(role: UserRole): ImageVector = when (role) {
    UserRole.OWNER -> Icons.Filled.AdminPanelSettings
    UserRole.ACCOUNTS -> Icons.Filled.AccountBalance
    UserRole.FRONT_DESK -> Icons.Filled.Badge
    UserRole.TRAINER -> Icons.Filled.School
}

private fun roleLabel(role: UserRole): String = when (role) {
    UserRole.OWNER -> "Owner — full access"
    UserRole.ACCOUNTS -> "Accounts — financial access"
    UserRole.FRONT_DESK -> "Front Desk — admissions & fee overview"
    UserRole.TRAINER -> "Trainer — attendance only"
}
