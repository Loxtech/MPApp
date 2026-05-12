package com.example.mpapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.mpapp.viewmodel.CatViewModel
import com.example.mpapp.viewmodel.CatUiState
import com.example.mpapp.sensor.rememberShakeDetector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatScreen(onBack: () -> Unit) {
    val viewModel: CatViewModel = viewModel { CatViewModel() }
    val uiState by viewModel.uiState.collectAsState()

    rememberShakeDetector {
        viewModel.fetchRandomCat()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Random Cat") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isPortrait = maxWidth < maxHeight
            if (isPortrait) {
                CatPortraitLayout(uiState, onRefresh = { viewModel.fetchRandomCat() })
            } else {
                CatLandscapeLayout(uiState, onRefresh = { viewModel.fetchRandomCat() })
            }
        }
    }
}

@Composable
fun CatPortraitLayout(uiState: CatUiState, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CatImage(uiState, modifier = Modifier.weight(1f).fillMaxWidth())
        Spacer(modifier = Modifier.height(24.dp))
        RefreshControls(onRefresh)
    }
}

@Composable
fun CatLandscapeLayout(uiState: CatUiState, onRefresh: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CatImage(uiState, modifier = Modifier.weight(1.2f).fillMaxHeight())
        Spacer(modifier = Modifier.width(24.dp))
        Column(
            modifier = Modifier.weight(0.8f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            RefreshControls(onRefresh)
        }
    }
}

@Composable
fun CatImage(uiState: CatUiState, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (uiState) {
                is CatUiState.Loading -> CircularProgressIndicator()
                is CatUiState.Success -> {
                    AsyncImage(
                        model = uiState.imageUrl,
                        contentDescription = "Random Cat",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
                is CatUiState.Error -> {
                    Text(
                        text = "Error: ${uiState.message}",
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RefreshControls(onRefresh: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onRefresh,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ny kat", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Ryst telefonen for en ny kat!",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
