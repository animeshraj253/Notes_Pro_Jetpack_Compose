package com.example.roomdbjc.repositories

import com.example.roomdbjc.room.NotesDao
import com.example.roomdbjc.room.NotesEntity
import kotlinx.coroutines.flow.Flow

/**
 * NotesRepository: The single source of truth for your data.
 *
 * In a professional app, you don't want your UI (Activity/ViewModel) talking directly
 * to the database. Instead, you use a Repository as a "middleman".
 *
 * In XML development, this is where you'd decide whether to load data from the network (API)
 * or from the local database (Room).
 */
class NotesRepository(private val notesDao: NotesDao) {

    /**
     * allNotes: Exposes the data from the DAO.
     * We use a Flow here so the UI can get real-time updates whenever the database changes.
     */
    val allNotes: Flow<List<NotesEntity>> = notesDao.getAllNotes()
    val allnotesASC : Flow<List<NotesEntity>> = notesDao.getAllNotesByAsc()

    /**
     * insert: A simple wrapper to call the DAO's insert method.
     */
    suspend fun insert(note: NotesEntity) {
        notesDao.insert(note)
    }

    /**
     * delete: A simple wrapper to call the DAO's delete method.
     */
    suspend fun delete(note: NotesEntity) {
        notesDao.delete(note)
    }
}