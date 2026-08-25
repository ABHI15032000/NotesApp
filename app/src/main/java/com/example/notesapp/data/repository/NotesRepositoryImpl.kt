package com.example.notesapp.data.repository

import com.example.notesapp.data.local.dao.NoteDao
import com.example.notesapp.data.local.entity.toDomain
import com.example.notesapp.data.local.entity.toEntity
import com.example.notesapp.domain.model.Note
import com.example.notesapp.domain.model.SyncStatus
import com.example.notesapp.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NotesRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao
) : NotesRepository {

    override fun observeNotes(): Flow<List<Note>> {
        return noteDao.observeNotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getNote(id: Long): Note? {
        return noteDao.getNoteById(id)?.toDomain()
    }

    override suspend fun createNote(note: Note) {
        val noteToInsert = note.copy(syncStatus = SyncStatus.PENDING_CREATE)
        noteDao.insertNote(noteToInsert.toEntity())
        // Trigger sync if possible (logic can be in UseCase or WorkManager)
    }

    override suspend fun updateNote(note: Note) {
        val noteToUpdate = note.copy(
            syncStatus = SyncStatus.PENDING_UPDATE,
            updatedAt = System.currentTimeMillis()
        )
        noteDao.updateNote(noteToUpdate.toEntity())
    }

    override suspend fun deleteNote(note: Note) {
        val noteToDelete = note.copy(
            syncStatus = SyncStatus.PENDING_DELETE,
            isDeleted = true,
            updatedAt = System.currentTimeMillis()
        )
        noteDao.updateNote(noteToDelete.toEntity())
    }

    override suspend fun sync() {
        val pendingNotes = noteDao.getPendingSyncNotes()
        pendingNotes.forEach { entity ->
            try {
                // Mock API Call
                // simulateApiCall(entity)
                
                if (entity.isDeleted) {
                    noteDao.deleteNote(entity)
                } else {
                    noteDao.markAsSynced(entity.id)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
