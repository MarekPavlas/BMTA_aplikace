package com.example.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.data.settings.AppSettings
import com.example.app.data.settings.GoalType
import com.example.app.data.settings.ThemeMode
import com.example.app.ui.AppViewModelProvider
import com.example.app.ui.common.ConfirmDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onManageSports: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteAllDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel.message) {
        viewModel.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Nastavení") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ThemeCard(
                    selected = settings.themeMode,
                    onSelect = viewModel::setThemeMode
                )
                GoalCard(
                    settings = settings,
                    onTypeChange = viewModel::setGoalType,
                    onValueChange = viewModel::changeGoalValue
                )
                DataCard(
                    onManageSports = onManageSports,
                    onAddDemoData = viewModel::addDemoData,
                    onDeleteAll = { showDeleteAllDialog = true }
                )
                Text(
                    text = "Workout Tracker · semestrální práce · Kotlin, Jetpack Compose, Room",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }

    if (showDeleteAllDialog) {
        ConfirmDialog(
            title = "Smazat všechny tréninky?",
            text = "Tuto akci nejde vrátit zpět. Sporty a nastavení zůstanou.",
            confirmLabel = "Smazat vše",
            onConfirm = {
                viewModel.deleteAllWorkouts()
                showDeleteAllDialog = false
            },
            onDismiss = { showDeleteAllDialog = false }
        )
    }
}

@Composable
private fun CardTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
    )
}

@Composable
private fun ThemeCard(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        CardTitle("Vzhled")
        Column(modifier = Modifier.selectableGroup()) {
            ThemeMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selected == mode,
                            onClick = { onSelect(mode) },
                            role = Role.RadioButton
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected == mode, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(mode.label)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun GoalCard(
    settings: AppSettings,
    onTypeChange: (GoalType) -> Unit,
    onValueChange: (Int) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        CardTitle("Týdenní cíl")
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GoalType.entries.forEach { type ->
                FilterChip(
                    selected = settings.goalType == type,
                    onClick = { onTypeChange(type) },
                    label = { Text(type.label) }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(
                onClick = { onValueChange(-1) },
                enabled = settings.goalValue > settings.goalType.step
            ) {
                Text("−", style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = "${settings.goalValue} ${settings.goalType.unit} týdně",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            )
            FilledTonalIconButton(
                onClick = { onValueChange(1) },
                enabled = settings.goalValue < settings.goalType.maxValue
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Zvýšit cíl")
            }
        }
    }
}

@Composable
private fun DataCard(
    onManageSports: () -> Unit,
    onAddDemoData: () -> Unit,
    onDeleteAll: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        CardTitle("Data")
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.clickable(onClick = onManageSports),
            headlineContent = { Text("Spravovat sporty") },
            supportingContent = { Text("Přidat, upravit nebo smazat druhy sportu") },
            trailingContent = {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        )
        HorizontalDivider()
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.clickable(onClick = onAddDemoData),
            headlineContent = { Text("Přidat ukázkové tréninky") },
            supportingContent = { Text("Vloží 12 tréninků za poslední 3 týdny") },
            trailingContent = { Icon(Icons.Filled.Add, contentDescription = null) }
        )
        HorizontalDivider()
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.clickable(onClick = onDeleteAll),
            headlineContent = {
                Text("Smazat všechny tréninky", color = MaterialTheme.colorScheme.error)
            },
            trailingContent = {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        )
    }
}
