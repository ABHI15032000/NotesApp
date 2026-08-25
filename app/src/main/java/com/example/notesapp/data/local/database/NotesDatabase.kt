package com.example.notesapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.notesapp.data.local.dao.NoteDao
import com.example.notesapp.data.local.entity.NoteEntity

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class NotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
