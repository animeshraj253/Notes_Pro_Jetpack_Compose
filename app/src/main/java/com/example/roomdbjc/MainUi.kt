package com.example.roomdbjc

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.roomdbjc.room.NotesEntity
import com.example.roomdbjc.utils.CustomNotesItems
import com.example.roomdbjc.utils.NoteEntryDialog
import com.example.roomdbjc.utils.SearchBarUi
import com.example.roomdbjc.viewModels.NotesViewModel
import kotlinx.coroutines.launch

/**
 * MainUi Composable: This is like your activity_main.xml, but written in Kotlin!
 * In XML, you'd define a RecyclerView and a TextView for the title. Here, we define them in code.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainUi(viewModel: NotesViewModel, modifier: Modifier = Modifier) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var _sortMode by rememberSaveable() {
        mutableStateOf(false)
    }

    val _isDarkMode = isSystemInDarkTheme()
    // collectAsState() is like observing LiveData in XML.
    // When the list in the database changes, this Composable automatically "re-draws" (recomposes).
    val todoList by viewModel.allNotes.collectAsState() // descending order list
    // val todoList by viewModel.allNotesByAsc.collectAsState() //
    val todoListAsc by viewModel.allNotesByAsc.collectAsState() // ascending order list

    // rememberLazyListState() is like keeping a reference to your LayoutManager in XML.
    val lState = rememberLazyListState()

    // This variable handles which note is being edited. In XML, you might pass data via Intent or a Dialog fragment.
    var noteToEdit by rememberSaveable { mutableStateOf<NotesEntity?>(null) }

    // State to track size for auto-scrolling.
    // In XML, you'd manually call recyclerView.smoothScrollToPosition(0) after adding to your Adapter.
    var previousListSize by rememberSaveable() { mutableStateOf(todoList.size) }

    // for searching item in the note
    var searchQuery by remember {
        mutableStateOf("")
    }

    // for showing search bar and hiding it
    var _showSearch by remember {
        mutableStateOf(false)
    }

    // animation scroll when new item is added,  LazyColumn should automatically scrolls to the new added item
    LaunchedEffect(todoList.size, todoListAsc.size) {
        val currentSize = if (_sortMode) todoList.size else todoListAsc.size

        if (currentSize > previousListSize) {
            if (_sortMode) {
                lState.animateScrollToItem(0) // descending , new at top
            } else {
                lState.animateScrollToItem(currentSize - 1) // ascending , new at bottom
            }
        }
        previousListSize = currentSize
    }

    // sccroll animation for short item . Find it yourself  have fun : )
    LaunchedEffect(_sortMode) {
        lState.animateScrollToItem(0 )
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding()) {
        // Surface is like your root Layout (e.g., FrameLayout) with a background color.
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding() // Ensures UI doesn't hide under status/navigation bars.
            )
            {
                // for search bar dude: )
                AnimatedVisibility (_showSearch){
                    SearchBarUi() {
                        searchQuery = it
                    }
                }
                Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                    // title of the app
                Text(
                    text = "My Notes",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .weight(1f),
                    color = MaterialTheme.colorScheme.onBackground
                )

                    // Button for search
                IconButton(onClick = {
                    _showSearch = !_showSearch
                    if(!_showSearch){
                        searchQuery=""
                    }
                },
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .shadow(4.dp, RoundedCornerShape(40.dp))
                        .background(
                            color = if (_isDarkMode) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                ) {
                    Icon(painterResource(if(_showSearch)  R.drawable.baseline_search_off_24  else R.drawable.outline_youtube_searched_for_24), contentDescription = "SearchBtn"
                        ,
                        tint = MaterialTheme.colorScheme.secondary);
                }
                    // button for filter
                IconButton(
                    onClick = {
                        _sortMode = !_sortMode
                    },
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .shadow(4.dp, RoundedCornerShape(40.dp))
                        .background(
                            color = if (_isDarkMode) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            shape = RoundedCornerShape(40.dp)
                        ),
                ) {
                    Icon(if (_sortMode) painterResource(R.drawable.outline_arrow_upward_24) else painterResource(R.drawable.outline_arrow_downward_24), contentDescription = "sortUp"
                        ,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

                // Conditional UI: No need for View.GONE or View.VISIBLE! We just use 'if'.
                if (todoList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No notes yet. Tap \uD83D\uDD8B to add one!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    // LazyColumn is the Jetpack Compose version of RecyclerView.
                    // No Adapters or ViewHolders needed!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp), // Replaces ItemDecoration spacing.
                        state = lState,
//                        reverseLayout = _sortMode
                    ) {
                        // items() defines how to render each row.
                        items(if(_sortMode) todoList.filter {item-> item.title.contains(searchQuery, ignoreCase = true) } else todoListAsc.filter {item->item.title.contains(searchQuery, ignoreCase = true)}
                            ,
                            key = { it.id }
                        )
                        { note ->
                            CustomNotesItems(
                                notes = note,
                                onDelete = {
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Note Deleted",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.addNote(note.title)
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Note Restore Successfully",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                    viewModel.deleteNote(note)
                                },
                                onClick = { noteToEdit = note },
                                modifier = Modifier.animateItem() // Built-in animation for list changes!
                            )
                        }
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(64.dp)
        ){data->
            Snackbar(
                snackbarData = data,
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface
            )
        }
    }


    // Show Dialog if noteToEdit is not null.
    // In XML, you'd show a DialogFragment. Here, it's just conditional UI.
    if (noteToEdit != null) {
        NoteEntryDialog(
            initialText = noteToEdit!!.title,
            title = "Edit Note",
            onDismiss = { noteToEdit = null },
            onSave = { updatedTitle ->
                viewModel.updateNote(noteToEdit!!.copy(title = updatedTitle))
                noteToEdit = null
            }
        )
    }
}





