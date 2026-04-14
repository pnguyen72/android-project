package com.example.project.ui.sync

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project.data.repo.SyncRepository
import com.example.project.ui.common.toRelativeTime
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SyncScreen(innerPadding: PaddingValues, repo: SyncRepository) {
    val viewModel: SyncViewModel = viewModel(factory = SyncViewModel.Factory(repo))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.errorEvents) {
        viewModel.errorEvents.collectLatest {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(viewModel.secretEvents) {
        viewModel.secretEvents.collectLatest {
            if (uiState.inputSecret.isBlank()) {
                copySecretToClipboard(it, context)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(36.dp)
    ) {
        Text("Sync", style = MaterialTheme.typography.headlineSmall)

        if (!uiState.isSecretLoaded) {
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Text("Enable sync")
                Switch(
                    checked = uiState.isSyncEnabled,
                    onCheckedChange = { viewModel.setSyncEnabled(it) },
                    enabled = !uiState.isToggling,
                )
            }

            val secret = uiState.secret
            if (secret != null) {
                Button(onClick = { copySecretToClipboard(secret, context) }) {
                    Text("Copy secret")
                }
            }
        }

        if (!uiState.isSyncEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Secret", style = MaterialTheme.typography.bodyMedium) },
                    value = uiState.inputSecret,
                    onValueChange = { viewModel.updateInputSecret(it) },
                )
                Text(
                    "Leave empty to make a new account",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }

        val lastSyncEpoch = uiState.lastSyncEpoch
        if (lastSyncEpoch == null) {
            Text(
                "Server unreachable",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.error
            )
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Last sync: ${lastSyncEpoch.toRelativeTime()}",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Button(onClick = { viewModel.forcePush() }) { Text("Push") }
                Button(onClick = { viewModel.pull() }) { Text("Pull") }
            }
        }
    }
}

fun copySecretToClipboard(secret: String, context: Context) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("User secret", secret)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Secret copied", Toast.LENGTH_SHORT).show()
}