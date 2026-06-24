package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ChatMessage
import com.example.data.repository.OracleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ChatViewModel(private val oracleRepository: OracleRepository) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "Greetings, traveler. I am the Film Oracle, your private AI cinema companion. Share with me your secret favorite directors, specific cinematic vibes, or ask me for hidden treasures similar to what you love. What shall we watch tonight?",
                isUser = false
            )
        )
    )
    val messages = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _inputField = MutableStateFlow("")
    val inputField = _inputField.asStateFlow()

    fun updateInputField(text: String) {
        _inputField.value = text
    }

    fun sendMessage() {
        val prompt = _inputField.value
        if (prompt.isBlank() || _isLoading.value) return

        _inputField.value = ""
        val userMessage = ChatMessage(text = prompt, isUser = true)
        
        // Append user prompt
        _messages.value = _messages.value + userMessage
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // Fetch context flows
                val profile = try { oracleRepository.userProfile.first() } catch (e: Exception) { null }
                val favs = try { oracleRepository.favorites.first() } catch (e: Exception) { emptyList() }
                val wl = try { oracleRepository.watchlist.first() } catch (e: Exception) { emptyList() }
                val hist = try { oracleRepository.watchedHistory.first() } catch (e: Exception) { emptyList() }

                // Fetch AI answer
                val rawHistory = _messages.value.dropLast(1) // History without the current prompt
                val responseText = oracleRepository.getChatResponse(
                    history = rawHistory,
                    query = prompt,
                    userProfile = profile,
                    watchlist = wl,
                    favorites = favs,
                    watchedHistory = hist
                )
                
                val oracleMessage = ChatMessage(text = responseText, isUser = false)
                _messages.value = _messages.value + oracleMessage
            } catch (e: Exception) {
                _messages.value = _messages.value + ChatMessage(
                    text = "Alas, my scrying glass is temporarily clouded to the digital winds. Please repeat your query shortly.",
                    isUser = false
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetChat() {
        _messages.value = listOf(
            ChatMessage(
                text = "My vision has cleared. I am prepared once more to scour the streams of cinematic destiny. Tell me, what stories are you seeking?",
                isUser = false
            )
        )
        _isLoading.value = false
        _inputField.value = ""
    }
}
