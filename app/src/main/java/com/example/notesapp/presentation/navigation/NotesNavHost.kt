package com.example.notesapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.notesapp.presentation.notes.NoteDetailScreen
import com.example.notesapp.presentation.notes.NotesScreen
import com.example.notesapp.presentation.posts.PostListScreen
import com.example.notesapp.presentation.search.SearchScreen

@Composable
fun NotesNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.PostList.route) {
        composable(Screen.PostList.route) {
            PostListScreen()
        }
        composable(Screen.Search.route) {
            SearchScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Notes.route) {
            NotesScreen(
                onNoteClick = { noteId ->
                    navController.navigate("${Screen.NoteDetail.route}/$noteId")
                },
                onAddNote = {
                    navController.navigate("${Screen.NoteDetail.route}/-1")
                }
            )
        }
        composable(
            route = "${Screen.NoteDetail.route}/{${Screen.NoteDetail.NOTE_ID_ARG}}",
            arguments = listOf(navArgument(Screen.NoteDetail.NOTE_ID_ARG) { type = NavType.StringType })
        ) {
            NoteDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
