package com.academy.manager.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.academy.manager.data.entity.User
import com.academy.manager.data.entity.UserRole
import com.academy.manager.ui.LocalAppContainer
import com.academy.manager.ui.appViewModelFactory
import com.academy.manager.ui.components.IconTile
import com.academy.manager.ui.components.pressScale
import com.academy.manager.ui.components.springEntrance
import com.academy.manager.ui.theme.AppleBlue
import com.academy.manager.ui.theme.AppleGreen
import com.academy.manager.ui.theme.AppleIndigo
import com.academy.manager.ui.theme.AppleOrange

@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    val container = LocalAppContainer.current
    val viewModel: LoginViewModel = viewModel(factory = appViewModelFactory(container) { LoginViewModel(it) })
    val users by viewModel.demoUsers.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            AppBadge(Modifier.springEntrance(0))
            Text(
                "Academy Manager",
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 24.dp).springEntrance(1)
            )
            Text(
                "Choose an account to sign in.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 36.dp).springEntrance(2)
            )
        }
        itemsIndexed(users, key = { _, u -> u.id }) { index, user ->
            val first = index == 0
            val last = index == users.lastIndex
            val shape = RoundedCornerShape(
                topStart = if (first) 14.dp else 0.dp, topEnd = if (first) 14.dp else 0.dp,
                bottomStart = if (last) 14.dp else 0.dp, bottomEnd = if (last) 14.dp else 0.dp
            )
            AccountRow(
                user = user,
                shape = shape,
                showDivider = !last,
                modifier = Modifier.springEntrance(3 + index),
                onClick = { viewModel.logIn(user, onLoggedIn) }
            )
        }
        item {
            Text(
                "Demo accounts · data stays on this device",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 14.dp).springEntrance(8)
            )
        }
    }
}

@Composable
private fun AppBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(96.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6)))),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
    }
}

@Composable
private fun AccountRow(
    user: User,
    shape: RoundedCornerShape,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val (icon, tint) = iconFor(user.role)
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
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                IconTile(icon, tint, size = 36.dp)
                Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(user.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        roleLabel(user.role),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline
                )
            }
            if (showDivider) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 66.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}

private fun iconFor(role: UserRole): Pair<ImageVector, Color> = when (role) {
    UserRole.OWNER -> Icons.Filled.AdminPanelSettings to AppleBlue
    UserRole.ACCOUNTS -> Icons.Filled.AccountBalance to AppleGreen
    UserRole.FRONT_DESK -> Icons.Filled.Badge to AppleOrange
    UserRole.TRAINER -> Icons.Filled.School to AppleIndigo
}

private fun roleLabel(role: UserRole): String = when (role) {
    UserRole.OWNER -> "Owner — full access"
    UserRole.ACCOUNTS -> "Accounts — financial access"
    UserRole.FRONT_DESK -> "Front Desk — admissions & fees"
    UserRole.TRAINER -> "Trainer — attendance only"
}
