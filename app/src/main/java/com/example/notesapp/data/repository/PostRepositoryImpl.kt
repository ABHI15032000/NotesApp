package com.example.notesapp.data.repository

import com.example.notesapp.data.remote.api.PostApi
import com.example.notesapp.domain.model.Post
import com.example.notesapp.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val postApi: PostApi
) : PostRepository {

    override fun getPosts(): Flow<List<Post>> = flow {
        emit(postApi.getPosts())
    }

    override fun searchPosts(query: String): Flow<List<Post>> = flow {
        val allPosts = postApi.getPosts()
        if (query.isBlank()) {
            emit(emptyList())
        } else {
            emit(allPosts.filter { it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true) })
        }
    }
}
