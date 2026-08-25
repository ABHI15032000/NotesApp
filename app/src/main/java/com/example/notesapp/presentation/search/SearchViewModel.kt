package com.example.notesapp.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.domain.model.Post
import com.example.notesapp.domain.usecase.SearchPostsUseCase
import com.example.notesapp.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchPostsUseCase: SearchPostsUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<UiState<List<Post>>>(UiState.Empty)
    val uiState = _uiState.asStateFlow()

    init {
        _searchQuery
            .debounce(400)
            .distinctUntilChanged()
            .onEach { query ->
                if (query.isBlank()) {
                    _uiState.value = UiState.Empty
                } else {
                    _uiState.value = UiState.Loading
                    performSearch(query)
                }
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    private suspend fun performSearch(query: String) {
        searchPostsUseCase(query)
            .catch { e ->
                _uiState.value = UiState.Error(e.message ?: "Unknown Error")
            }
            .collect { results ->
                if (results.isEmpty()) {
                    _uiState.value = UiState.Empty
                } else {
                    _uiState.value = UiState.Success(results)
                }
            }
    }
}
