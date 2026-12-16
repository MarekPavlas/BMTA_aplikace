package com.example.app.ui.sports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.data.local.SportWithCount
import com.example.app.ui.AppViewModelProvider
import com.example.app.ui.common.ConfirmDialog
import com.example.app.ui.common.Format
import com.example.app.ui.common.SportBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportsScreen(
    onNavigateUp: () -> Unit,
    viewModel: SportsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val sports by viewModel.sports.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(viewModel.message) {
        viewModel.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sporty") },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zpět")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::startAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Přidat sport")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            items(sports, key = { it.sport.id }) { item ->
                SportRow(
                    item = item,
                    onEdit = { viewModel.startEdit(item.sport) },
                    onDelete = {
                        if (item.workoutCount > 0) {
                            viewModel.delete(item) // jen zobrazí hlášku, že sport nejde smazat
                        } else {
                            pendingDeleteId = item.sport.id
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }

    viewModel.dialog?.let { dialog ->
        SportDialog(
            state = dialog,
            onStateChange = viewModel::updateDialog,
            onConfirm = viewModel::saveDialog,
            onDismiss = viewModel::dismissDialog
        )
    }

    val toDelete = sports.firstOrNull { it.sport.id == pendingDeleteId }
    if (toDelete != null) {
        ConfirmDialog(
            title = "Smazat sport?",
            text = "Sport „${toDelete.sport.name}“ bude odstraněn.",
            confirmLabel = "Smazat",
            onConfirm = {
                viewModel.delete(toDelete)
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null }
        )
    }
}

@Composable
private fun SportRow(
    item: SportWithCount,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val supporting = buildString {
        append(Format.workoutCount(item.workoutCount))
        if (item.sport.tracksDistance) append(" · měří vzdálenost")
    }
    ListItem(
        modifier = Modifier.clickable(onClick = onEdit),
        leadingContent = { SportBadge(emoji = item.sport.emoji) },
        headlineContent = { Text(item.sport.name) },
        supportingContent = { Text(supporting) },
        trailingContent = {
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Upravit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Smazat")
                }
            }
        }
    )
}

@Composable
private fun SportDialog(
    state: SportDialogState,
    onStateChange: (SportDialogState) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (state.isNew) "Nový sport" else "Upravit sport") },
        text = {
            val nameError = state.nameError
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = { onStateChange(state.copy(name = it)) },
                    label = { Text("Název") },
                    isError = state.nameError != null,
                    supportingText = if (nameError != null) {
                        { Text(nameError) }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Ikona", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SPORT_EMOJIS) { emoji ->
                        FilterChip(
                            selected = state.emoji == emoji,
                            onClick = { onStateChange(state.copy(emoji = emoji)) },
                            label = { Text(emoji) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Měřit vzdálenost (km)",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = state.tracksDistance,
                        onCheckedChange = { onStateChange(state.copy(tracksDistance = it)) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Uložit") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Zrušit") }
        }
    )
}
