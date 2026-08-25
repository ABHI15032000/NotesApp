package com.example.notesapp.data.remote.api

import com.example.notesapp.domain.model.Post
import retrofit2.http.GET

interface PostApi {
    @GET("posts")
    suspend fun getPosts(): List<Post>
}
