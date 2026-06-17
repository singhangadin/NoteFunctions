package `in`.singhangad.notefunctions

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import `in`.singhangad.notefunctions.presentation.editor.NoteEditorScreen
import `in`.singhangad.notefunctions.presentation.notes.NotesScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          NotesScreen(
            onAddNote = { backStack.add(NoteEditor()) },
            onEditNote = { id -> backStack.add(NoteEditor(noteId = id)) },
            modifier = Modifier.fillMaxSize(),
          )
        }
        entry<NoteEditor> { key ->
          NoteEditorScreen(
            noteId = key.noteId,
            onDone = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize(),
          )
        }
      },
  )
}
