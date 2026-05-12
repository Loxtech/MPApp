package com.example.mpapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import com.example.mpapp.data.CatResponse

class CatViewModel : ViewModel() {
    // Opsætning af HTTP-klienten til netværkskald med JSON-understøttelse
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true // Ignorerer ukendte felter i JSON svaret
                coerceInputValues = true // Håndterer manglende værdier mere robust
            })
        }
    }

    private val settings = Settings()
    private val HISTORY_KEY = "cat_history"

    // Tilstand for brugerfladen (Loading, Success eller Error)
    private val _uiState = MutableStateFlow<CatUiState>(CatUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        fetchRandomCat()
    }

    // Henter et tilfældigt kattebillede fra nettet
    fun fetchRandomCat() {
        viewModelScope.launch {
            _uiState.value = CatUiState.Loading
            try {
                // Sender GET forespørgsel til API'et
                val response: CatResponse = client.get("https://cataas.com/cat?json=true").body()
                val imageUrl = "https://cataas.com/cat/${response.realId}"
                
                _uiState.value = CatUiState.Success(imageUrl)
                saveToHistory(imageUrl) // Gemmer billedet i den lokale historik
            } catch (e: Exception) {
                _uiState.value = CatUiState.Error(e.message ?: "Ukendt fejl")
            }
        }
    }

    // Gemmer URL'en på billedet lokalt via Multiplatform Settings
    private fun saveToHistory(imageUrl: String) {
        val currentHistory = settings.getString(HISTORY_KEY, "")
        val newHistory = if (currentHistory.isEmpty()) {
            imageUrl
        } else {
            // Tilføjer det nye billede først i en kommasepareret liste
            "$imageUrl,$currentHistory"
        }
        settings[HISTORY_KEY] = newHistory
    }

    override fun onCleared() {
        client.close() // Lukker netværksforbindelsen når ViewModel fjernes
    }
}

// Mulige tilstande for katte-skærmen
sealed class CatUiState {
    object Loading : CatUiState()
    data class Success(val imageUrl: String) : CatUiState()
    data class Error(val message: String) : CatUiState()
}
