package com.example.roomdbjc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.roomdbjc.room.NotesDatabase
import com.example.roomdbjc.repositories.NotesRepository
import com.example.roomdbjc.ui.theme.RoomDBJCTheme
import com.example.roomdbjc.utils.NoteEntryDialog
import com.example.roomdbjc.viewModels.NotesViewModel
import com.example.roomdbjc.viewModels.NotesViewModelFactory

/*
-----------------------  NOTE -------------------------------------
    most of the comments are added by AI to help you understand the components.
    Few are added by me
    If you find some comments out of context please dont panic I changes a lot of code after addiing comment plase ENJOY : )








..................................................................................................
....................................................................................................

*/


/**
 * MainActivity: The entry point of your app.
 * In XML development, this is where you'd call setContentView(R.layout.activity_main).
 * In Compose, we use setContent { } to define the UI directly in Kotlin.
 */
class MainActivity : ComponentActivity() {

    // These 'by lazy' blocks are like initializing your Database and Repository in onCreate,
    // but they only happen when first needed.
    private val database by lazy { NotesDatabase.getDatabase(this) }
    private val repository by lazy { NotesRepository(database.notesDao()) }

    // viewModels { } is the modern way to get a ViewModel. 
    // It's like ViewModelProviders.of(this).get(NotesViewModel::class.java) in the old days.
    private val viewModel: NotesViewModel by viewModels {
        NotesViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // enableEdgeToEdge() makes your app draw behind the status and navigation bars (modern look!).
        enableEdgeToEdge()
        
        setContent {
            // RoomDBJCTheme is your app's "Style" (like themes.xml). 
            // It provides colors and typography to everything inside it.
            RoomDBJCTheme {
                
                // 'remember' keeps this variable safe when the UI refreshes (recomposes).
                // 'mutableStateOf' tells Compose to watch this variable; if it changes, refresh the UI!
                // This replaces the need for manual View.VISIBLE/GONE toggling.
                var showDialog by remember { mutableStateOf(false) }

                // Scaffold is a helper that gives you a standard screen structure (top bar, bottom bar, FAB).
                // In XML, you might use a CoordinatorLayout with an AppBarLayout and a FAB.
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    floatingActionButton = {
                        // FloatingActionButton is exactly what it sounds like!
                        FloatingActionButton(
                            modifier = Modifier.padding(4.dp),
                            onClick = {
                                showDialog = true }, // When clicked, show our dialog state.
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.outline_ink_pen_24),
                                contentDescription = "Add Note"
                            )
                        }
                    }
                ) { padding ->
                    // padding here ensures our content doesn't get covered by the bars or FAB.
                    // We pass the viewModel down to MainUi so it can display the list of notes.
                    MainUi(
                        viewModel = viewModel,
                        modifier = Modifier.padding(padding)
                    )

                    // Conditional UI: If showDialog is true, show the NoteEntryDialog.
                    // In XML, you'd call dialog.show(). Here, you just declare it should exist.

                    if(showDialog) {
                        NoteEntryDialog(
                            onDismiss = { showDialog = false },
                            onSave = { title ->
                                viewModel.addNote(title)
                                showDialog = false
                            }
                        )
                    }
                }
            }
        }
    }
}
