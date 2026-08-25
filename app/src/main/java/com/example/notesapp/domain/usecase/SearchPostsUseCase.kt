package com.example.notesapp.domain.usecase

import com.example.notesapp.domain.model.Post
import com.example.notesapp.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchPostsUseCase @Inject constructor(
    private val repository: PostRepository
) {
    operator fun invoke(query: String): Flow<List<Post>> = repository.searchPosts(query)
}
