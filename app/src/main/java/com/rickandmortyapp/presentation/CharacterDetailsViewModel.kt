package com.rickandmortyapp.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rickandmortyapp.data.local.entity.CharacterEntity
import com.rickandmortyapp.data.repository.CharactersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterDetailsViewModel @Inject constructor(
    private val repo: CharactersRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val id: Int = checkNotNull(savedStateHandle["id"])
    val character: StateFlow<CharacterEntity?> =
        repo.observeCharacter(id).stateIn(viewModelScope, SharingStarted.Lazily, null)

    var isLoading by mutableStateOf(false)
        private set
    var error: String? by mutableStateOf(null)
        private set

    fun refresh() = viewModelScope.launch {
        isLoading = true; error = null
        try {
            repo.refreshCharacter(id)
        } catch (e: Exception) {
            error = e.message ?: "Ошибка загрузки"
        } finally {
            isLoading = false
        }
    }
}
