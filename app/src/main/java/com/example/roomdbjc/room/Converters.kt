
package com.example.roomdbjc.room

import androidx.room.TypeConverter
import java.util.Date

/**
 * Converters: A translator for Room.
 * 
 * Room database can only store primitive types like strings, integers, and longs. 
 * It doesn't know how to store a 'Date' object directly.
 * 
 * In XML development, you might have manually converted dates to strings before saving them.
 * Here, we provide these two functions so Room can automatically convert back and forth 
 * between a 'Date' (which we use in Kotlin) and a 'Long' (which Room saves as a timestamp).
 */
class Converters {
    /**
     * fromTimestamp: Converts a Long (from the database) back into a Date object.
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    /**
     * dateToTimestamp: Converts a Date object into a Long so it can be saved in the database.
     */
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
