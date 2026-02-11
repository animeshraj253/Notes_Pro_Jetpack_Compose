
package com.example.roomdbjc.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.time.Instant

/**
 * NotesEntity: This class defines what a "Note" looks like in your database.
 * 
 * In XML development, think of this as defining the columns of a table in SQLite.
 * The '@Entity' annotation tells Room that this class should be a table named 'notes_table'.
 */
@Entity(tableName = "notes_table")
data class NotesEntity (
    /**
     * id: The unique identifier for each note.
     * '@PrimaryKey(autoGenerate = true)' means Room will automatically give 
     * each new note a unique number (1, 2, 3...), so you don't have to!
     */
    @PrimaryKey(autoGenerate = true)
    val id : Int = 0,
    
    /**
     * title: The actual text content of the note.
     */
    val title : String,
    
    /**
     * createdAt: The date and time when the note was made.
     * We use a default value so it's automatically set to "now" when created.
     */
    val createdAt : Date = Date.from(Instant.now())
)

