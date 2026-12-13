package com.example.app.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.data.local.WorkoutWithSport
import com.example.app.ui.AppViewModelProvider
import com.example.app.ui.common.ConfirmDialog
import com.example.app.ui.common.EmptyState
import com.example.app.ui.common.Format
import com.example.app.ui.common.SportBadge
import com.example.app.ui.common.StatTile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    onNavigateUp: () -> Unit,
    onEditWorkout: (Long) -> Unit,
    viewModel: WorkoutDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val workout = uiState.workout

    LaunchedEffect(viewModel.isDeleted) {
        if (viewModel.isDeleted) onNavigateUp()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail tréninku") },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zpět")
                    }
                },
                actions = {
                    if (workout != null) {
                        IconButton(onClick = { onEditWorkout(workout.workout.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Upravit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Smazat")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                workout == null -> EmptyState(
                    emoji = "🤷",
                    title = "Trénink nebyl nalezen",
                    message = "Mohl být mezitím smazán."
                )
                else -> WorkoutDetailContent(
                    item = workout,
                    showActionButtons = false,
                    onEdit = { onEditWorkout(workout.workout.id) },
                    onDelete = { showDeleteDialog = true }
                )
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "Smazat trénink?",
            text = "Trénink bude trvale odstraněn.",
            confirmLabel = "Smazat",
            onConfirm = {
                showDeleteDialog = false
                viewModel.delete()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

/**
 * Obsah detailu tréninku. Používá se na samostatné obrazovce i v pravém
 * panelu vedle seznamu (na šířku).
 */
@Composable
fun WorkoutDetailContent(
    item: WorkoutWithSport,
    showActionButtons: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val workout = item.workout
    val distance = workout.distanceKm?.takeIf { it > 0 }

    val tiles = buildList {
        add("Délka" to Format.duration(workout.durationMinutes))
        if (distance != null) {
            add("Vzdálenost" to Format.distance(distance))
            Format.pace(workout.durationMinutes, distance)?.let { add("Tempo" to it) }
            Format.speed(workout.durationMinutes, distance)?.let { add("Prům. rychlost" to it) }
        }
        workout.calories?.let { add("Kalorie" to "$it kcal") }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SportBadge(emoji = item.sport.emoji, size = 64.dp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(text = item.sport.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = Format.longDate(workout.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (label, value) ->
                    StatTile(label = label, value = value, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (workout.note.isNotBlank()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Poznámka", style = MaterialTheme.typography.labelLarge)
                    Text(text = workout.note, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (showActionButtons) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Smazat")
                }
                Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Upravit")
                }
            }
        }
    }
}
