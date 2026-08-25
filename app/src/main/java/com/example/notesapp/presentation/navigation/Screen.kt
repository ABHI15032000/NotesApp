package com.example.notesapp.presentation.navigation

import com.example.notesapp.domain.model.Post

sealed class Screen(val route: String) {
    data object PostList : Screen("post_list")
    data object Search : Screen("search")
    data object Notes : Screen("notes")
    data object NoteDetail : Screen("note_detail") {
        const val NOTE_ID_ARG = "noteId"
    }
}
