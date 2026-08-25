package com.example.notesapp.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.domain.model.Note
import com.example.notesapp.domain.usecase.ObserveNotesUseCase
import com.example.notesapp.domain.usecase.SyncNotesUseCase
import com.example.notesapp.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val observeNotesUseCase: ObserveNotesUseCase,
    private val syncNotesUseCase: SyncNotesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Note>>>(UiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeNotesUseCase()
                .onEach { notes ->
                    if (notes.isEmpty()) {
                        _uiState.value = UiState.Empty
                    } else {
                        _uiState.value = UiState.Success(notes)
                    }
                }
                .launchIn(this)
            
            // Initial sync
            syncNotesUseCase()
        }
    }

    fun syncNotes() {
        viewModelScope.launch {
            syncNotesUseCase()
        }
    }
}
