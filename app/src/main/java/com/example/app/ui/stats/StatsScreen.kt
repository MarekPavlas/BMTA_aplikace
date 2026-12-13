package com.example.app.ui.stats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.data.local.PeriodSummary
import com.example.app.data.local.SportSummary
import com.example.app.data.local.WorkoutWithSport
import com.example.app.data.settings.GoalType
import com.example.app.ui.AppViewModelProvider
import com.example.app.ui.common.Format
import com.example.app.ui.common.PeriodFilter
import com.example.app.ui.common.SportBadge
import com.example.app.ui.common.StatTile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onOpenWorkout: (Long) -> Unit,
    viewModel: StatsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Statistiky") }) }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            val wide = maxWidth >= 600.dp

            if (wide) {
                // Na šířku dva sloupce vedle sebe
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, top = 8.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        uiState.goal?.let { GoalCard(it) }
                        PeriodChips(uiState.period, viewModel::selectPeriod)
                        SummaryCard(uiState.summary)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(end = 16.dp, top = 8.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SportBreakdownCard(uiState.sportSummaries)
                        RecordsCard(uiState.records, onOpenWorkout)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    uiState.goal?.let { GoalCard(it) }
                    PeriodChips(uiState.period, viewModel::selectPeriod)
                    SummaryCard(uiState.summary)
                    SportBreakdownCard(uiState.sportSummaries)
                    RecordsCard(uiState.records, onOpenWorkout)
                }
            }
        }
    }
}

@Composable
private fun PeriodChips(
    selected: PeriodFilter,
    onSelect: (PeriodFilter) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        items(listOf(PeriodFilter.WEEK, PeriodFilter.MONTH, PeriodFilter.YEAR, PeriodFilter.ALL)) { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelect(period) },
                label = { Text(period.label) }
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun GoalCard(goal: GoalProgress) {
    val currentText = when (goal.type) {
        GoalType.WORKOUTS -> goal.current.toInt().toString()
        GoalType.MINUTES -> goal.current.toInt().toString()
        GoalType.KILOMETERS -> Format.number(goal.current, 1)
    }
    val remaining = goal.target - goal.current

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionTitle("Týdenní cíl")
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$currentText / ${goal.target} ${goal.type.unit}",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { goal.fraction },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (goal.isReached) {
                    "Cíl na tento týden je splněný 🎉"
                } else {
                    val rest = when (goal.type) {
                        GoalType.KILOMETERS -> Format.number(remaining, 1)
                        else -> kotlin.math.ceil(remaining).toInt().toString()
                    }
                    "Do splnění zbývá $rest ${goal.type.unit}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SummaryCard(summary: PeriodSummary) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle("Souhrn")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Tréninky", summary.workoutCount.toString(), Modifier.weight(1f))
                StatTile("Celkový čas", Format.duration(summary.totalMinutes), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Vzdálenost", Format.distance(summary.totalDistanceKm), Modifier.weight(1f))
                StatTile("Kalorie", "${summary.totalCalories} kcal", Modifier.weight(1f))
            }
            if (summary.workoutCount > 0) {
                Text(
                    text = "Průměrně ${Format.duration(summary.totalMinutes / summary.workoutCount)} na trénink",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SportBreakdownCard(sportSummaries: List<SportSummary>) {
    val maxMinutes = sportSummaries.maxOfOrNull { it.totalMinutes } ?: 0

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle("Podle sportů")
            if (sportSummaries.isEmpty()) {
                Text(
                    text = "V tomto období nejsou žádné tréninky.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            sportSummaries.forEach { sport ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SportBadge(emoji = sport.emoji, size = 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = sport.name, style = MaterialTheme.typography.titleSmall)
                        val details = listOfNotNull(
                            Format.workoutCount(sport.workoutCount),
                            Format.duration(sport.totalMinutes),
                            sport.totalDistanceKm.takeIf { it > 0 }?.let { Format.distance(it) }
                        ).joinToString(" · ")
                        Text(
                            text = details,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = {
                                if (maxMinutes == 0) 0f else sport.totalMinutes.toFloat() / maxMinutes
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordsCard(
    records: PersonalRecords,
    onOpenWorkout: (Long) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionTitle("Osobní rekordy")
            if (records.isEmpty) {
                Text(
                    text = "Rekordy se objeví po prvním tréninku.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            records.longest?.let {
                RecordRow("Nejdelší trénink", Format.duration(it.workout.durationMinutes), it, onOpenWorkout)
            }
            records.farthest?.let {
                RecordRow("Nejdelší vzdálenost", Format.distance(it.workout.distanceKm ?: 0.0), it, onOpenWorkout)
            }
            records.mostCalories?.let {
                RecordRow("Nejvíc kalorií", "${it.workout.calories ?: 0} kcal", it, onOpenWorkout)
            }
        }
    }
}

@Composable
private fun RecordRow(
    title: String,
    value: String,
    item: WorkoutWithSport,
    onOpenWorkout: (Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenWorkout(item.workout.id) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "🏆", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge)
            Text(
                text = "${item.sport.emoji} ${item.sport.name} · ${Format.date(item.workout.date)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
