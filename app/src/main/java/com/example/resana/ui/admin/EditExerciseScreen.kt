package com.example.resana.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.resana.model.Difficulty
import com.example.resana.model.MediaType
import com.example.resana.model.MuscleGroup
import com.example.resana.ui.components.VideoPlayer
import com.example.resana.ui.theme.ResanaTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditExerciseScreen(
    exerciseId: String? = null,
    viewModel: EditExerciseViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    LaunchedEffect(exerciseId) {
        viewModel.loadExercise(exerciseId)
    }

    val currentId by viewModel.exerciseId.collectAsState()
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val muscleGroup by viewModel.muscleGroup.collectAsState()
    val difficulty by viewModel.difficulty.collectAsState()
    val mediaType by viewModel.mediaType.collectAsState()
    val mediaUrl by viewModel.mediaUrl.collectAsState()
    val defaultSets by viewModel.defaultSets.collectAsState()
    val defaultReps by viewModel.defaultReps.collectAsState()
    val durationSeconds by viewModel.durationSeconds.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val isEditing = currentId != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edytuj ćwiczenie" else "Dodaj nowe ćwiczenie",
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

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.setTitle(it) },
                label = { Text("Tytuł ćwiczenia *") },
                placeholder = { Text("np. Pompki klasyczne") },
                isError = errorMessage != null && title.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.setDescription(it) },
                label = { Text("Opis ćwiczenia") },
                placeholder = { Text("Dokładne instrukcje wykonania...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            // Muscle Group Selector
            Text(
                text = "Partia mięśniowa:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MuscleGroup.entries.forEach { group ->
                    val selected = group == muscleGroup
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setMuscleGroup(group) },
                        label = { Text(group.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            // Difficulty Selector
            Text(
                text = "Poziom trudności:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Difficulty.entries.forEach { diff ->
                    val selected = diff == difficulty
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setDifficulty(diff) },
                        label = { Text(diff.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        )
                    )
                }
            }

            // Media Type Selector
            Text(
                text = "Typ multimediów:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = mediaType == MediaType.IMAGE,
                    onClick = { viewModel.setMediaType(MediaType.IMAGE) },
                    label = { Text(MediaType.IMAGE.displayName) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Image, contentDescription = null) }
                )
                FilterChip(
                    selected = mediaType == MediaType.VIDEO,
                    onClick = { viewModel.setMediaType(MediaType.VIDEO) },
                    label = { Text(MediaType.VIDEO.displayName) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Videocam, contentDescription = null) }
                )
            }

            // Media URL Input & Live Preview
            OutlinedTextField(
                value = mediaUrl,
                onValueChange = { viewModel.setMediaUrl(it) },
                label = { Text("Link URL do zdjęcia / wideo") },
                placeholder = { Text("https://example.com/media.mp4 lub .jpg") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (mediaUrl.isNotBlank()) {
                Text(
                    text = "Podgląd multimediów:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (mediaType == MediaType.VIDEO) {
                        VideoPlayer(
                            videoUrl = mediaUrl,
                            modifier = Modifier.fillMaxSize(),
                            autoPlay = false
                        )
                    } else {
                        AsyncImage(
                            model = mediaUrl,
                            contentDescription = "Podgląd",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Defaults: Sets, Reps, Duration
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Domyślne parametry ćwiczenia:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    // Sets Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Domyślna liczba serii:")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.setDefaultSets(defaultSets - 1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "-")
                            }
                            Text(
                                text = "$defaultSets",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            IconButton(
                                onClick = { viewModel.setDefaultSets(defaultSets + 1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "+")
                            }
                        }
                    }

                    // Reps Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Domyślna liczba powtórzeń:")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.setDefaultReps(defaultReps - 1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "-")
                            }
                            Text(
                                text = "$defaultReps",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            IconButton(
                                onClick = { viewModel.setDefaultReps(defaultReps + 1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "+")
                            }
                        }
                    }

                    // Duration Input (0 if not timed)
                    OutlinedTextField(
                        value = if (durationSeconds > 0) "$durationSeconds" else "",
                        onValueChange = { input ->
                            val parsed = input.toIntOrNull() ?: 0
                            viewModel.setDurationSeconds(parsed)
                        },
                        label = { Text("Czas w sekundach (opcjonalnie, 0 = powtórzenia)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Save Button
            Button(
                onClick = {
                    if (viewModel.saveExercise()) {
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
                    text = if (isEditing) "Zapisz zmiany" else "Dodaj ćwiczenie",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditExerciseScreenPreview() {
    ResanaTheme {
        EditExerciseScreen()
    }
}
