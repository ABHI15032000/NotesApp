package com.example.notesapp.presentation.notes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.domain.model.Note
import com.example.notesapp.domain.model.SyncStatus
import com.example.notesapp.domain.repository.NotesRepository
import com.example.notesapp.domain.usecase.CreateNoteUseCase
import com.example.notesapp.domain.usecase.DeleteNoteUseCase
import com.example.notesapp.domain.usecase.UpdateNoteUseCase
import com.example.notesapp.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    private val notesRepository: NotesRepository,
    private val createNoteUseCase: CreateNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val noteId: Long? = savedStateHandle.get<String>(Screen.NoteDetail.NOTE_ID_ARG)?.toLongOrNull()

    private val _note = MutableStateFlow<Note?>(null)
    val note = _note.asStateFlow()

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _content = MutableStateFlow("")
    val content = _content.asStateFlow()

    init {
        noteId?.let { id ->
            if (id != -1L) {
                viewModelScope.launch {
                    val existingNote = notesRepository.getNote(id)
                    existingNote?.let {
                        _note.value = it
                        _title.value = it.title
                        _content.value = it.content
                    }
                }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _title.value = newTitle
    }

    fun onContentChange(newContent: String) {
        _content.value = newContent
    }

    fun saveNote(onComplete: () -> Unit) {
        viewModelScope.launch {
            val currentNote = _note.value
            if (currentNote != null) {
                updateNoteUseCase(currentNote.copy(title = _title.value, content = _content.value))
            } else {
                createNoteUseCase(Note(title = _title.value, content = _content.value))
            }
            onComplete()
        }
    }

    fun deleteNote(onComplete: () -> Unit) {
        viewModelScope.launch {
            _note.value?.let {
                deleteNoteUseCase(it)
                onComplete()
            }
        }
    }
}
