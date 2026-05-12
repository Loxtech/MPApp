package com.example.mpapp.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.mpapp.viewmodel.DisneyViewModel
import com.example.mpapp.viewmodel.DisneyUiState
import com.example.mpapp.viewmodel.QuizState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisneyScreen(onBack: () -> Unit) {
    val viewModel: DisneyViewModel = viewModel { DisneyViewModel() }
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Disney Quiz") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {
                is DisneyUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is DisneyUiState.Error -> Text(
                    text = "Fejl: ${state.message}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
                is DisneyUiState.Quiz -> QuizContent(
                    state = state.state,
                    onAnswer = { viewModel.submitAnswer(it) },
                    onNext = { viewModel.nextQuestion() }
                )
            }
        }
    }
}

@Composable
fun QuizContent(
    state: QuizState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isPortrait = maxWidth < maxHeight

        if (isPortrait) {
            PortraitQuizLayout(state, onAnswer, onNext)
        } else {
            LandscapeQuizLayout(state, onAnswer, onNext)
        }
    }
}

@Composable
fun PortraitQuizLayout(
    state: QuizState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CharacterImage(state.character.imageUrl, modifier = Modifier.weight(1f).fillMaxWidth())
        Spacer(modifier = Modifier.height(24.dp))
        QuizControls(state, onAnswer, onNext)
    }
}

@Composable
fun LandscapeQuizLayout(
    state: QuizState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CharacterImage(state.character.imageUrl, modifier = Modifier.weight(1f).fillMaxHeight())
        Spacer(modifier = Modifier.width(24.dp))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            QuizControls(state, onAnswer, onNext)
        }
    }
}

@Composable
fun CharacterImage(imageUrl: String?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.large
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Disney Character",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun QuizControls(
    state: QuizState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Hvem er dette?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        state.options.forEach { option ->
            val isSelected = state.selectedId == option._id
            val isCorrect = option._id == state.character._id
            
            val containerColor by animateColorAsState(
                when {
                    state.selectedId == null -> MaterialTheme.colorScheme.primaryContainer
                    isCorrect -> Color(0xFF4CAF50) // Green
                    isSelected -> Color(0xFFF44336) // Red
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )

            Button(
                onClick = { if (state.selectedId == null) onAnswer(option._id) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = if (state.selectedId != null) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                ),
                shape = MaterialTheme.shapes.medium,
                enabled = state.selectedId == null || isSelected || isCorrect
            ) {
                Text(option.name, fontSize = 16.sp, textAlign = TextAlign.Center)
            }
        }

        if (state.selectedId != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(0.6f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Næste")
            }
        }
    }
}
