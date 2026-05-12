package com.example.mpapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    val spicedColorScheme = lightColorScheme(
        primary = Color(0xFFFF5722), // Deep Orange
        secondary = Color(0xFF009688), // Teal
        background = Color(0xFFF5F5F5), // Background
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color.Black,
        surface = Color(0xFFF5F5F5),
        onSurface = Color.Black
    )

    MaterialTheme(colorScheme = spicedColorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            var currentScreen by rememberSaveable { mutableStateOf(Screen.Main) }

            when (currentScreen) {
                Screen.Main -> MainMenuScreen(
                    onNavigateToCat = { currentScreen = Screen.Cat },
                    onNavigateToHistory = { currentScreen = Screen.History },
                    onNavigateToDisney = { currentScreen = Screen.Disney }
                )
                Screen.Cat -> CatScreen(onBack = { currentScreen = Screen.Main })
                Screen.History -> HistoryScreen(onBack = { currentScreen = Screen.Main })
                Screen.Disney -> DisneyScreen(onBack = { currentScreen = Screen.Main })
                else -> MainMenuScreen({}, {}, {}) // Fallback
            }
        }
    }
}

enum class Screen {
    Main, Cat, History, Disney
}

@Composable
fun MainMenuScreen(
    onNavigateToCat: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToDisney: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
    ) {
        val isPortrait = maxWidth < maxHeight

        if (isPortrait) {
            PortraitLayout(onNavigateToCat, onNavigateToHistory, onNavigateToDisney)
        } else {
            LandscapeLayout(onNavigateToCat, onNavigateToHistory, onNavigateToDisney)
        }
    }
}

@Composable
fun PortraitLayout(
    onNavigateToCat: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToDisney: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppTitle()
        Spacer(modifier = Modifier.height(48.dp))
        MenuButtons(
            onNavigateToCat = onNavigateToCat,
            onNavigateToHistory = onNavigateToHistory,
            onNavigateToDisney = onNavigateToDisney,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LandscapeLayout(
    onNavigateToCat: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToDisney: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AppTitle(modifier = Modifier.weight(1f))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MenuButtons(
                onNavigateToCat = onNavigateToCat,
                onNavigateToHistory = onNavigateToHistory,
                onNavigateToDisney = onNavigateToDisney,
                modifier = Modifier.fillMaxWidth(0.8f)
            )
        }
    }
}

@Composable
fun AppTitle(modifier: Modifier = Modifier) {
    Text(
        text = "Kat & Disney App",
        style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 40.sp,
            lineHeight = 48.sp
        ),
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
fun MenuButtons(
    onNavigateToCat: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToDisney: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MainMenuButton("Se katte", onClick = onNavigateToCat)
        MainMenuButton("Tidligere katte", onClick = onNavigateToHistory)
        MainMenuButton("Disney Quiz", onClick = onNavigateToDisney)
        MainMenuButton("Afslut", onClick = { exitApp() }, isSecondary = true)
    }
}

@Composable
fun MainMenuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSecondary: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = if (isSecondary) {
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        } else {
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        },
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
