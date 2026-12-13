package com.example.app.ui.workouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.data.local.SportEntity
import com.example.app.data.local.WorkoutWithSport
import com.example.app.ui.AppViewModelProvider
import com.example.app.ui.common.ConfirmDialog
import com.example.app.ui.common.EmptyState
import com.example.app.ui.common.Format
import com.example.app.ui.common.PeriodFilter
import com.example.app.ui.common.SportBadge
import com.example.app.ui.detail.WorkoutDetailContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutListScreen(
    onAddWorkout: () -> Unit,
    onOpenWorkout: (Long) -> Unit,
    onEditWorkout: (Long) -> Unit,
    viewModel: WorkoutListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Moje tréninky") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddWorkout,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Přidat trénink") }
            )
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Na širokém displeji (na šířku / tablet) seznam + detail vedle sebe
            val twoPane = maxWidth >= 600.dp

            if (twoPane) {
                Row(modifier = Modifier.fillMaxSize()) {
                    WorkoutListPane(
                        uiState = uiState,
                        query = viewModel.query,
                        hasActiveFilters = viewModel.hasActiveFilters,
                        onQueryChange = viewModel::onQueryChange,
                        onSportFilterChange = viewModel::onSportFilterChange,
                        onPeriodChange = viewModel::onPeriodChange,
                        onClearFilters = viewModel::clearFilters,
                        onWorkoutClick = viewModel::selectWorkout,
                        selectedId = uiState.selectedWorkout?.workout?.id,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        val selected = uiState.selectedWorkout
                        if (selected == null) {
                            EmptyState(
                                emoji = "👈",
                                title = "Vyber trénink",
                                message = "Detail tréninku se zobrazí tady."
                            )
                        } else {
                            WorkoutDetailContent(
                                item = selected,
                                showActionButtons = true,
                                onEdit = { onEditWorkout(selected.workout.id) },
                                onDelete = { showDeleteDialog = true }
                            )
                        }
                    }
                }
            } else {
                WorkoutListPane(
                    uiState = uiState,
                    query = viewModel.query,
                    hasActiveFilters = viewModel.hasActiveFilters,
                    onQueryChange = viewModel::onQueryChange,
                    onSportFilterChange = viewModel::onSportFilterChange,
                    onPeriodChange = viewModel::onPeriodChange,
                    onClearFilters = viewModel::clearFilters,
                    onWorkoutClick = onOpenWorkout,
                    selectedId = null,
                    modifier = Modifier.fillMaxSize()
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
                viewModel.deleteSelected()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun WorkoutListPane(
    uiState: WorkoutListUiState,
    query: String,
    hasActiveFilters: Boolean,
    onQueryChange: (String) -> Unit,
    onSportFilterChange: (Long?) -> Unit,
    onPeriodChange: (PeriodFilter) -> Unit,
    onClearFilters: () -> Unit,
    onWorkoutClick: (Long) -> Unit,
    selectedId: Long?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Hledat sport nebo poznámku") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Smazat hledání")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        SportFilterRow(
            sports = uiState.sports,
            selectedSportId = uiState.sportFilter,
            onSportFilterChange = onSportFilterChange
        )
        PeriodFilterRow(
            selected = uiState.period,
            onPeriodChange = onPeriodChange
        )

        when {
            uiState.isLoading -> Unit
            uiState.workouts.isEmpty() && hasActiveFilters -> EmptyState(
                emoji = "🔍",
                title = "Nic nenalezeno",
                message = "Zkus změnit hledání nebo filtry.",
                modifier = Modifier.weight(1f),
                action = { OutlinedButton(onClick = onClearFilters) { Text("Zrušit filtry") } }
            )
            uiState.workouts.isEmpty() -> EmptyState(
                emoji = "🏃",
                title = "Zatím žádné tréninky",
                message = "Přidej svůj první trénink tlačítkem dole.",
                modifier = Modifier.weight(1f)
            )
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "${Format.workoutCount(uiState.workouts.size)} · ${Format.duration(uiState.totalMinutes)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(uiState.workouts, key = { it.workout.id }) { item ->
                    WorkoutCard(
                        item = item,
                        selected = item.workout.id == selectedId,
                        onClick = { onWorkoutClick(item.workout.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun SportFilterRow(
    sports: List<SportEntity>,
    selectedSportId: Long?,
    onSportFilterChange: (Long?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedSportId == null,
                onClick = { onSportFilterChange(null) },
                label = { Text("Všechny sporty") }
            )
        }
        items(sports, key = { it.id }) { sport ->
            FilterChip(
                selected = selectedSportId == sport.id,
                onClick = {
                    onSportFilterChange(if (selectedSportId == sport.id) null else sport.id)
                },
                label = { Text("${sport.emoji} ${sport.name}") }
            )
        }
    }
}

@Composable
private fun PeriodFilterRow(
    selected: PeriodFilter,
    onPeriodChange: (PeriodFilter) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(PeriodFilter.entries) { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onPeriodChange(period) },
                label = { Text(period.label) }
            )
        }
    }
}

@Composable
fun WorkoutCard(
    item: WorkoutWithSport,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val workout = item.workout
    val details = listOfNotNull(
        Format.duration(workout.durationMinutes),
        workout.distanceKm?.takeIf { it > 0 }?.let { Format.distance(it) },
        workout.calories?.let { "$it kcal" }
    ).joinToString(" · ")

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = if (selected) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SportBadge(emoji = item.sport.emoji)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.sport.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = Format.date(workout.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(text = details, style = MaterialTheme.typography.bodyMedium)
                if (workout.note.isNotBlank()) {
                    Text(
                        text = workout.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
