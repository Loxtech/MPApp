package com.example.mpapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.mpapp.viewmodel.HistoryViewModel
import com.example.mpapp.data.Kat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val viewModel: HistoryViewModel = viewModel { HistoryViewModel() }
    val history by viewModel.history.collectAsState()
    val selectedCat by viewModel.selectedCat.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kattehistorik") },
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
                HistoryPortraitLayout(
                    history = history,
                    selectedCat = selectedCat,
                    onCatClick = { viewModel.selectCat(it) }
                )
            } else {
                HistoryLandscapeLayout(
                    history = history,
                    selectedCat = selectedCat,
                    onCatClick = { viewModel.selectCat(it) }
                )
            }
        }
    }
}

@Composable
fun HistoryPortraitLayout(
    history: List<Kat>,
    selectedCat: Kat?,
    onCatClick: (Kat) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        HistoryList(
            history = history,
            modifier = Modifier.weight(1f),
            onCatClick = onCatClick
        )
        if (selectedCat != null) {
            Spacer(modifier = Modifier.height(16.dp))
            SelectedCatCard(selectedCat, modifier = Modifier.fillMaxWidth().height(300.dp))
        }
    }
}

@Composable
fun HistoryLandscapeLayout(
    history: List<Kat>,
    selectedCat: Kat?,
    onCatClick: (Kat) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        HistoryList(
            history = history,
            modifier = Modifier.weight(1f),
            onCatClick = onCatClick
        )
        Spacer(modifier = Modifier.width(16.dp))
        Box(modifier = Modifier.weight(1.5f)) {
            if (selectedCat != null) {
                SelectedCatCard(selectedCat, modifier = Modifier.fillMaxSize())
            } else {
                Text(
                    "Vælg en kat fra listen",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
fun HistoryList(
    history: List<Kat>,
    modifier: Modifier = Modifier,
    onCatClick: (Kat) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(history) { item ->
            Button(
                onClick = { onCatClick(item) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Kat ID: ${item.id}")
            }
        }
        if (history.isEmpty()) {
            item {
                Text(
                    "Ingen katte fundet endnu",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun SelectedCatCard(cat: Kat, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = MaterialTheme.shapes.large
    ) {
        AsyncImage(
            model = cat.imageUrl,
            contentDescription = "Selected Cat",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}
