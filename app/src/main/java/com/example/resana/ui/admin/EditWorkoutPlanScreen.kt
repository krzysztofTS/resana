package com.example.resana.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.PlanExerciseItem
import com.example.resana.ui.components.DifficultyBadge
import com.example.resana.ui.components.MuscleGroupTag
import com.example.resana.ui.theme.ResanaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWorkoutPlanScreen(
    planId: String? = null,
    viewModel: EditWorkoutPlanViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    LaunchedEffect(planId) {
        viewModel.loadPlan(planId)
    }

    val currentId by viewModel.planId.collectAsState()
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val category by viewModel.category.collectAsState()
    val level by viewModel.level.collectAsState()
    val coverImageUrl by viewModel.coverImageUrl.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val availableExercises by viewModel.availableExercises.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val isEditing = currentId != null

    var showExercisePickerDialog by remember { mutableStateOf(false) }
    var editingItemIndex by remember { mutableStateOf<Int?>(null) }

    if (showExercisePickerDialog) {
        ExercisePickerModalDialog(
            availableExercises = availableExercises,
            onDismiss = { showExercisePickerDialog = false },
            onAddExercise = { exercise, sets, reps, duration, rest ->
                viewModel.addExerciseToPlan(exercise, sets, reps, duration, rest)
                showExercisePickerDialog = false
            }
        )
    }

    if (editingItemIndex != null) {
        val index = editingItemIndex!!
        val itemToEdit = exercises.getOrNull(index)
        if (itemToEdit != null) {
            EditPlanExerciseItemDialog(
                item = itemToEdit,
                onDismiss = { editingItemIndex = null },
                onSave = { updatedItem ->
                    viewModel.updateExerciseInPlan(index, updatedItem)
                    editingItemIndex = null
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edytuj zestaw ćwiczeń" else "Dodaj nowy zestaw ćwiczeń",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Powrót"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Plan Title
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.setTitle(it) },
                label = { Text("Nazwa planu / zestawu *") },
                placeholder = { Text("np. Trening FBW dla Początkujących") },
                isError = errorMessage != null && title.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Plan Description
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.setDescription(it) },
                label = { Text("Opis zestawu") },
                placeholder = { Text("Cel treningowy i zalecenia...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            // Category Input
            OutlinedTextField(
                value = category,
                onValueChange = { viewModel.setCategory(it) },
                label = { Text("Kategoria planu") },
                placeholder = { Text("np. Siłowy, Kardio, Rozciąganie") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Category suggestions chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("Siłowy", "Kardio", "FBW", "Rozciąganie").forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { viewModel.setCategory(cat) },
                        label = { Text(cat) }
                    )
                }
            }

            // Level / Difficulty Selector
            Text(
                text = "Poziom zaawansowania:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Difficulty.entries.forEach { diff ->
                    val selected = diff == level
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setLevel(diff) },
                        label = { Text(diff.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        )
                    )
                }
            }

            // Cover Image URL & Live Preview
            OutlinedTextField(
                value = coverImageUrl,
                onValueChange = { viewModel.setCoverImageUrl(it) },
                label = { Text("URL okładki (opcjonalnie)") },
                placeholder = { Text("https://example.com/cover.jpg") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (coverImageUrl.isNotBlank()) {
                Text(
                    text = "Podgląd okładki:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    AsyncImage(
                        model = coverImageUrl,
                        contentDescription = "Okładka",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Interactive Exercise List Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ćwiczenia w zestawie (${exercises.size}):",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = { showExercisePickerDialog = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dodaj ćwiczenie")
                }
            }

            if (exercises.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Brak ćwiczeń w zestawie. Kliknij przycisk '+ Dodaj ćwiczenie', aby wybrać ćwiczenia z bazy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exercises.forEachIndexed { idx, item ->
                        PlanExerciseItemCard(
                            index = idx,
                            item = item,
                            totalCount = exercises.size,
                            onMoveUp = { viewModel.moveExercise(idx, idx - 1) },
                            onMoveDown = { viewModel.moveExercise(idx, idx + 1) },
                            onEdit = { editingItemIndex = idx },
                            onDelete = { viewModel.removeExerciseFromPlan(idx) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Save Plan Button
            Button(
                onClick = {
                    if (viewModel.savePlan()) {
                        onNavigateBack()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditing) "Zapisz zmiany w zestawie" else "Utwórz zestaw ćwiczeń",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun PlanExerciseItemCard(
    index: Int,
    item: PlanExerciseItem,
    totalCount: Int,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Index Badge
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${index + 1}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.exercise.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MuscleGroupTag(muscleGroup = item.exercise.muscleGroup)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Serie: ${item.customSets}  |  ${if (item.exercise.isTimed) "${item.customDurationSeconds}s" else "${item.customReps} powt."}  |  Przerwa: ${item.restBetweenSetsSeconds}s",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Controls: Move up/down, Edit, Delete
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMoveUp, enabled = index > 0) {
                    Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = "W górę", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onMoveDown, enabled = index < totalCount - 1) {
                    Icon(imageVector = Icons.Default.ArrowDownward, contentDescription = "W dół", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onEdit) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edytuj", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Usuń", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun ExercisePickerModalDialog(
    availableExercises: List<Exercise>,
    onDismiss: () -> Unit,
    onAddExercise: (exercise: Exercise, sets: Int, reps: Int, duration: Int, rest: Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }

    var customSets by remember { mutableIntStateOf(3) }
    var customReps by remember { mutableIntStateOf(10) }
    var customDuration by remember { mutableIntStateOf(0) }
    var restBetweenSets by remember { mutableIntStateOf(60) }

    val filtered = availableExercises.filter { ex ->
        searchQuery.isBlank() ||
                ex.title.contains(searchQuery, ignoreCase = true) ||
                ex.description.contains(searchQuery, ignoreCase = true)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedExercise == null) "Wybierz ćwiczenie z bazy" else "Dostosuj parametry ćwiczenia",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Zamknij")
                    }
                }

                if (selectedExercise == null) {
                    // Search exercises
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Szukaj ćwiczenia...") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(filtered) { _, exercise ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedExercise = exercise
                                        customSets = exercise.defaultSets
                                        customReps = exercise.defaultReps
                                        customDuration = exercise.durationSeconds
                                        restBetweenSets = 60
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exercise.title,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(
                                            modifier = Modifier.padding(top = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            MuscleGroupTag(muscleGroup = exercise.muscleGroup)
                                            DifficultyBadge(difficulty = exercise.difficulty)
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Wybierz",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val ex = selectedExercise!!

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = ex.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            MuscleGroupTag(muscleGroup = ex.muscleGroup)
                        }
                    }

                    // Adjust parameters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Liczba serii:")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (customSets > 1) customSets -= 1 }) {
                                Icon(Icons.Default.Remove, contentDescription = "-")
                            }
                            Text("$customSets", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { customSets += 1 }) {
                                Icon(Icons.Default.Add, contentDescription = "+")
                            }
                        }
                    }

                    if (!ex.isTimed) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Powtórzenia:")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (customReps > 1) customReps -= 1 }) {
                                    Icon(Icons.Default.Remove, contentDescription = "-")
                                }
                                Text("$customReps", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                IconButton(onClick = { customReps += 1 }) {
                                    Icon(Icons.Default.Add, contentDescription = "+")
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = "$customDuration",
                            onValueChange = { customDuration = it.toIntOrNull() ?: 0 },
                            label = { Text("Czas (sekundy)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Przerwa (sekundy):")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (restBetweenSets > 10) restBetweenSets -= 10 }) {
                                Icon(Icons.Default.Remove, contentDescription = "-10s")
                            }
                            Text("${restBetweenSets}s", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { restBetweenSets += 10 }) {
                                Icon(Icons.Default.Add, contentDescription = "+10s")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { selectedExercise = null }) {
                            Text("Wróć")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onAddExercise(ex, customSets, customReps, customDuration, restBetweenSets)
                            }
                        ) {
                            Text("Dodaj do zestawu")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditPlanExerciseItemDialog(
    item: PlanExerciseItem,
    onDismiss: () -> Unit,
    onSave: (PlanExerciseItem) -> Unit
) {
    var sets by remember { mutableIntStateOf(item.customSets) }
    var reps by remember { mutableIntStateOf(item.customReps) }
    var duration by remember { mutableIntStateOf(item.customDurationSeconds) }
    var rest by remember { mutableIntStateOf(item.restBetweenSetsSeconds) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edytuj parametry: ${item.exercise.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Liczba serii:")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (sets > 1) sets -= 1 }) { Icon(Icons.Default.Remove, contentDescription = "-") }
                        Text("$sets", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { sets += 1 }) { Icon(Icons.Default.Add, contentDescription = "+") }
                    }
                }

                if (!item.exercise.isTimed) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Powtórzenia:")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (reps > 1) reps -= 1 }) { Icon(Icons.Default.Remove, contentDescription = "-") }
                            Text("$reps", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { reps += 1 }) { Icon(Icons.Default.Add, contentDescription = "+") }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = "$duration",
                        onValueChange = { duration = it.toIntOrNull() ?: 0 },
                        label = { Text("Czas w sekundach") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Przerwa w sekundach:")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (rest > 10) rest -= 10 }) { Icon(Icons.Default.Remove, contentDescription = "-10s") }
                        Text("${rest}s", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { rest += 10 }) { Icon(Icons.Default.Add, contentDescription = "+10s") }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        item.copy(
                            customSets = sets,
                            customReps = reps,
                            customDurationSeconds = duration,
                            restBetweenSetsSeconds = rest
                        )
                    )
                }
            ) {
                Text("Zapisz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun EditWorkoutPlanScreenPreview() {
    ResanaTheme {
        EditWorkoutPlanScreen()
    }
}
