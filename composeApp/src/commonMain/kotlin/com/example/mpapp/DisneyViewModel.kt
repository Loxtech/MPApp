package com.example.mpapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class DisneyCharacter(
    val _id: Int,
    val name: String,
    val imageUrl: String? = null
)

@Serializable
data class DisneyResponse(
    val data: List<DisneyCharacter>
)

data class QuizState(
    val character: DisneyCharacter,
    val options: List<DisneyCharacter>,
    val selectedId: Int? = null,
    val isCorrect: Boolean? = null
)

sealed class DisneyUiState {
    object Loading : DisneyUiState()
    data class Quiz(val state: QuizState) : DisneyUiState()
    data class Error(val message: String) : DisneyUiState()
}

class DisneyViewModel : ViewModel() {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }

    private var allCharacters = emptyList<DisneyCharacter>()
    private val recentCorrectIds = mutableListOf<Int>()

    private val _uiState = MutableStateFlow<DisneyUiState>(DisneyUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadCharacters()
    }

    private fun loadCharacters() {
        viewModelScope.launch {
            try {
                val response: DisneyResponse = client.get("https://api.disneyapi.dev/character?pageSize=100").body()
                allCharacters = response.data.filter { it.imageUrl != null }
                if (allCharacters.isEmpty()) {
                    _uiState.value = DisneyUiState.Error("No characters found")
                } else {
                    nextQuestion()
                }
            } catch (e: Exception) {
                _uiState.value = DisneyUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun nextQuestion() {
        if (allCharacters.isEmpty()) return
        
        _uiState.value = DisneyUiState.Loading
        
        val availableForCorrect = allCharacters.filter { it._id !in recentCorrectIds }
        val correct = availableForCorrect.random()
        
        // Update variety rule
        recentCorrectIds.add(correct._id)
        if (recentCorrectIds.size > 5) {
            recentCorrectIds.removeAt(0)
        }

        val distractors = allCharacters.filter { it._id != correct._id }.shuffled().take(2)
        val options = (distractors + correct).shuffled()

        _uiState.value = DisneyUiState.Quiz(
            QuizState(
                character = correct,
                options = options
            )
        )
    }

    fun submitAnswer(characterId: Int) {
        val currentState = _uiState.value
        if (currentState is DisneyUiState.Quiz) {
            val isCorrect = characterId == currentState.state.character._id
            _uiState.value = DisneyUiState.Quiz(
                currentState.state.copy(
                    selectedId = characterId,
                    isCorrect = isCorrect
                )
            )
        }
    }

    override fun onCleared() {
        client.close()
    }
}
