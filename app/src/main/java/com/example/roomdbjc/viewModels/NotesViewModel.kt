package com.example.roomdbjc.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.roomdbjc.room.NotesEntity
import com.example.roomdbjc.repositories.NotesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * NotesViewModel: The "Brain" of your UI.
 *
 * In the old XML way, you might have loaded data directly in the Activity using a Cursor or AsyncTask.
 * In modern Android, the ViewModel survives screen rotations (like when the user flips their phone)
 * so your data doesn't get lost.
 */
class NotesViewModel(private val repository: NotesRepository) : ViewModel() {


    /**
     * allNotes: This is a stream of data (Flow) that tells the UI what to show.
     *
     * In XML development, this replaces the need for 'LiveData' observers that manually
     * update the RecyclerView Adapter every time something changes.
     * 'stateIn' converts the cold database flow into a 'StateFlow' that the UI can "collect" and listen to.
     */
    val allNotes: StateFlow<List<NotesEntity>> = repository.allNotes
        .stateIn(
            scope = viewModelScope, // Ties the data loading to the ViewModel's lifecycle.
            started = SharingStarted.WhileSubscribed(5000), // Keeps the database connection alive for 5 seconds after the app goes to background.
            initialValue = emptyList() // Starts with an empty list so the UI doesn't crash while loading.
        )
    val allNotesByAsc : StateFlow<List<NotesEntity>> = repository.allnotesASC
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * addNote: Function to save a new note.
     *
     * We use 'viewModelScope.launch' to run this on a background thread.
     * In XML development, you might have used an 'AsyncTask' or a 'Thread' to avoid blocking the Main UI thread.
     */
    fun addNote(title: String) {
        viewModelScope.launch {
            if (title.isNotBlank()) {
                repository.insert(NotesEntity(title = title))
            }
        }
    }

    /**
     * updateNote: Updates an existing note in the database.
     *
     * Since we configured our Room DAO with 'OnConflictStrategy.REPLACE',
     * calling 'insert' with an existing ID will automatically update the record.
     */
    fun updateNote(note: NotesEntity) {
        viewModelScope.launch {
            if (note.title.isNotBlank()) {
                repository.insert(note) 
            }
        }
    }

    /**
     * deleteNote: Removes a note from the database.
     *
     * Again, this runs on a background thread to keep the UI smooth and lag-free.
     */
    fun deleteNote(note: NotesEntity) {
        viewModelScope.launch {
            repository.delete(note)
        }
    }
}

/**
 * NotesViewModelFactory: A "Factory" that creates our ViewModel.
 *
 * Because our 'NotesViewModel' needs a 'repository' in its constructor,
 * Android doesn't know how to create it by default. We use this factory
 * to tell Android: "Hey, use this repository to build the ViewModel."
 */
class NotesViewModelFactory(private val repository: NotesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
