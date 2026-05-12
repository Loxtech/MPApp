package com.example.mpapp

import androidx.lifecycle.ViewModel
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Kat(val id: String, val imageUrl: String)

class HistoryViewModel : ViewModel() {
    private val settings = Settings()
    private val HISTORY_KEY = "cat_history"

    private val _history = MutableStateFlow<List<Kat>>(emptyList())
    val history = _history.asStateFlow()

    private val _selectedCat = MutableStateFlow<Kat?>(null)
    val selectedCat = _selectedCat.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        val historyString = settings.getString(HISTORY_KEY, "")
        if (historyString.isNotEmpty()) {
            val urls = historyString.split(",").take(20)
            val items = urls.map { url ->
                val id = url.substringAfterLast("/")
                Kat(id, url)
            }
            _history.value = items
        }
    }

    fun selectCat(item: Kat) {
        _selectedCat.value = item
    }
}
