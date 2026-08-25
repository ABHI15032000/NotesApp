package com.example.notesapp.domain.repository

import com.example.notesapp.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    fun getPosts(): Flow<List<Post>>
    fun searchPosts(query: String): Flow<List<Post>>
}
