
package com.example.roomdbjc.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * NotesDao: Data Access Object for Notes.
 * 
 * This interface tells Room how to interact with the database. You define methods here,
 * and Room writes the actual SQL code for you at compile time.
 * Think of this as a super-powered SQLite helper where you don't have to write the queries yourself.
 */
@Dao
interface NotesDao  {

    /**
     * insert: Inserts a new note. If a note with the same ID already exists, it gets replaced.
     * 'OnConflictStrategy.REPLACE' is useful for updating existing items easily.
     * The 'suspend' keyword means this function can be paused and resumed, so it must be called 
     * from a coroutine (like in our ViewModel) to avoid blocking the main thread.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notes : NotesEntity)

    /**
     * update: Updates an existing note. (We're using 'insert' for both in this app).
     */
    @Update
    suspend fun update(notes : NotesEntity)

    /**
     * delete: Removes a note from the database.
     */
    @Delete
    suspend fun delete(notes : NotesEntity)

    /**
     * getAllNotes: Gets all notes from the 'notes_table', ordered by the newest first.
     * It returns a 'Flow'. A Flow is a stream of data that automatically sends updates 
     * whenever the table content changes. This is much more efficient than using a 'LiveData' 
     * which re-queries the database every time.
     */
    @Query("SELECT * FROM notes_table ORDER BY createdAt DESC")
    fun getAllNotes() : Flow<List<NotesEntity>>

    @Query("SELECT * FROM notes_table ORDER BY createdAt ASC")
    fun getAllNotesByAsc() : Flow<List<NotesEntity>>

}
