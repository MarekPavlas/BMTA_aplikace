package com.example.app.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.ui.AppViewModelProvider
import com.example.app.ui.common.Format
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutEditScreen(
    onNavigateUp: () -> Unit,
    viewModel: WorkoutEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val sports by viewModel.sports.collectAsStateWithLifecycle()
    val form = viewModel.form
    val errors = viewModel.errors
    val selectedSport = sports.firstOrNull { it.id == form.sportId }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel.isSaved) {
        if (viewModel.isSaved) onNavigateUp()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditMode) "Upravit trénink" else "Nový trénink") },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zpět")
                    }
                },
                actions = {
                    TextButton(
                        onClick = viewModel::save,
                        enabled = !viewModel.isLoading && !viewModel.isSaving
                    ) { Text("Uložit") }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sport
                Text("Sport", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sports, key = { it.id }) { sport ->
                        FilterChip(
                            selected = form.sportId == sport.id,
                            onClick = { viewModel.updateForm(form.copy(sportId = sport.id)) },
                            label = { Text("${sport.emoji} ${sport.name}") }
                        )
                    }
                }
                errors.sport?.let { ErrorText(it) }

                // Datum
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.DateRange, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Datum: ${Format.date(form.date)}")
                }
                errors.date?.let { ErrorText(it) }

                // Délka
                OutlinedTextField(
                    value = form.duration,
                    onValueChange = { viewModel.updateForm(form.copy(duration = it)) },
                    label = { Text("Délka (minuty) *") },
                    isError = errors.duration != null,
                    supportingText = errorSupportingText(errors.duration),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Vzdálenost – jen u sportů, kde dává smysl
                if (selectedSport?.tracksDistance == true) {
                    OutlinedTextField(
                        value = form.distance,
                        onValueChange = { viewModel.updateForm(form.copy(distance = it)) },
                        label = { Text("Vzdálenost (km)") },
                        isError = errors.distance != null,
                        supportingText = errorSupportingText(errors.distance),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Kalorie
                OutlinedTextField(
                    value = form.calories,
                    onValueChange = { viewModel.updateForm(form.copy(calories = it)) },
                    label = { Text("Spálené kalorie (kcal)") },
                    isError = errors.calories != null,
                    supportingText = errorSupportingText(errors.calories),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Poznámka
                OutlinedTextField(
                    value = form.note,
                    onValueChange = { viewModel.updateForm(form.copy(note = it)) },
                    label = { Text("Poznámka") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = viewModel::save,
                    enabled = !viewModel.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (viewModel.isEditMode) "Uložit změny" else "Přidat trénink")
                }
            }
        }
    }

    if (showDatePicker) {
        val todayMillis = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = form.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= todayMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        viewModel.updateForm(form.copy(date = date))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Zrušit") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/** Text chyby pod polem formuláře (null = žádná chyba). */
private fun errorSupportingText(error: String?): (@Composable () -> Unit)? =
    if (error == null) null else {
        { Text(error) }
    }

@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall
    )
}
