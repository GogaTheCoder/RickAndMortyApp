package com.rickandmortyapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.rickandmortyapp.data.repository.CharactersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val repository: CharactersRepository
) : ViewModel() {

    private val _name = MutableStateFlow<String?>(null)
    private val _status = MutableStateFlow<String?>(null)
    private val _species = MutableStateFlow<String?>(null)

    val characters = combine(_name, _status, _species) { name, status, species ->
        Triple(name, status, species)
    }.flatMapLatest { (name, status, species) ->
        repository.getCharactersFiltered(name, status, species)
    }.cachedIn(viewModelScope)

    fun updateName(query: String) {
        _name.value = if (query.isBlank()) null else query
    }

    fun updateStatus(status: String?) { _status.value = status }
    fun updateSpecies(species: String?) { _species.value = species }

    fun refresh() = viewModelScope.launch { _name.value = _name.value }

}
