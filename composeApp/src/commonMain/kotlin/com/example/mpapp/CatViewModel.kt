package com.example.mpapp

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

@Serializable
data class CatResponse(
    @SerialName("_id") val _id: String? = null,
    val id: String? = null,
    val mimetype: String? = null,
    val tags: List<String>? = null
) {
    val realId: String get() = _id ?: id ?: ""
}

class CatViewModel : ViewModel() {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }
    }

    private val settings = Settings()
    private val HISTORY_KEY = "cat_history"

    private val _uiState = MutableStateFlow<CatUiState>(CatUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        fetchRandomCat()
    }

    fun fetchRandomCat() {
        viewModelScope.launch {
            _uiState.value = CatUiState.Loading
            try {
                val response: CatResponse = client.get("https://cataas.com/cat?json=true").body()
                val imageUrl = "https://cataas.com/cat/${response.realId}"
                _uiState.value = CatUiState.Success(imageUrl)
                saveToHistory(imageUrl)
            } catch (e: Exception) {
                _uiState.value = CatUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun saveToHistory(imageUrl: String) {
        val currentHistory = settings.getString(HISTORY_KEY, "")
        val newHistory = if (currentHistory.isEmpty()) {
            imageUrl
        } else {
            "$imageUrl,$currentHistory"
        }
        settings[HISTORY_KEY] = newHistory
    }

    override fun onCleared() {
        client.close()
    }
}

sealed class CatUiState {
    object Loading : CatUiState()
    data class Success(val imageUrl: String) : CatUiState()
    data class Error(val message: String) : CatUiState()
}
