package com.nyx.skynet

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatViewModel : ViewModel() {

    val messages = mutableStateListOf<OllamaClient.Msg>()
    var input by mutableStateOf("")
    var model by mutableStateOf("dolphin-mistral")
    var loading by mutableStateOf(false)
    var status by mutableStateOf("")
    val models = mutableStateListOf<String>()

    init { refreshModels() }

    fun refreshModels() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) {
                runCatching { OllamaClient.listModels() }.getOrDefault(emptyList())
            }
            models.clear()
            models.addAll(list)
            if (list.isNotEmpty() && model !in list) model = list.first()
            status = if (list.isEmpty()) "Ollama offline ou sem modelo"
                     else "SKYNET online • ${list.size} modelos"
        }
    }

    fun send() {
        val text = input.trim()
        if (text.isEmpty() || loading) return

        input = ""
        messages.add(OllamaClient.Msg("user", text))
        val aiIndex = messages.size
        messages.add(OllamaClient.Msg("assistant", ""))
        loading = true

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    OllamaClient.chatStream(model, messages.subList(0, aiIndex).toList()) { chunk ->
                        viewModelScope.launch(Dispatchers.Main) {
                            val cur = messages[aiIndex].content
                            messages[aiIndex] = OllamaClient.Msg("assistant", cur + chunk)
                        }
                    }
                }.onFailure { e ->
                    viewModelScope.launch(Dispatchers.Main) {
                        messages[aiIndex] = OllamaClient.Msg("assistant", "erro: ${e.message}")
                    }
                }
            }
            loading = false
        }
    }
}
