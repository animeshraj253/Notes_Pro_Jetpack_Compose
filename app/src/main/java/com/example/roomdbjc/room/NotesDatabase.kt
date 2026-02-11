
package com.example.roomdbjc.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * NotesDatabase: The main entry point to your app's local database.
 * 
 * In XML development, you might have used SQLiteOpenHelper to create and manage your database.
 * Room is an "Abstraction Layer" on top of SQLite, making it much easier and safer to use.
 */
@Database(entities = [NotesEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class) // Tells Room how to handle complex data types (like Date).
abstract class NotesDatabase : RoomDatabase() {

    /**
     * This provides access to the DAO (Data Access Object).
     */
    abstract fun notesDao(): NotesDao

    companion object {
        /**
         * @Volatile ensures that the database instance is always up-to-date across different threads.
         * This prevents bugs where one part of the app sees the database while another doesn't.
         */
        @Volatile
        private var INSTANCE: NotesDatabase? = null

        /**
         * getDatabase: A "Singleton" function.
         * 
         * In XML development, you'd want to make sure you only have ONE database instance running 
         * to save memory and avoid crashes. This function checks if an instance already exists; 
         * if not, it builds a new one.
         */
        fun getDatabase(context: Context): NotesDatabase {
            return INSTANCE ?: synchronized(this) {
                // Building the actual database file.
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NotesDatabase::class.java,
                    "notes_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
