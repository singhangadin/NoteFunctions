package `in`.singhangad.notefunctions.presentation.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.singhangad.notefunctions.domain.model.Note
import `in`.singhangad.notefunctions.theme.NoteFunctionsTheme

@Composable
fun NotesScreen(
  onAddNote: () -> Unit,
  onEditNote: (Int) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: NotesViewModel = hiltViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  NotesScreen(
    state = state,
    onEvent = viewModel::onEvent,
    onAddNote = onAddNote,
    onEditNote = onEditNote,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NotesScreen(
  state: NotesUiState,
  onEvent: (NotesEvent) -> Unit,
  onAddNote: () -> Unit,
  onEditNote: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    topBar = { CenterAlignedTopAppBar(title = { Text("Notes") }) },
    floatingActionButton = {
      FloatingActionButton(onClick = onAddNote) {
        Icon(Icons.Rounded.Add, contentDescription = "New note")
      }
    },
  ) { innerPadding ->
    if (state.isEmpty) {
      EmptyState(Modifier.fillMaxSize().padding(innerPadding))
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = innerPadding.calculateTopPadding() + 8.dp,
          bottom = innerPadding.calculateBottomPadding() + 88.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(state.notes, key = { it.id }) { note ->
          NoteCard(
            note = note,
            onClick = { onEditNote(note.id) },
            onDelete = { onEvent(NotesEvent.DeleteNote(note.id)) },
          )
        }
      }
    }
  }
}

@Composable
private fun NoteCard(note: Note, onClick: () -> Unit, onDelete: () -> Unit) {
  ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = note.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        if (note.content.isNotBlank()) {
          Text(
            text = note.content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
      }
      IconButton(onClick = onDelete) {
        Icon(
          Icons.Outlined.DeleteOutline,
          contentDescription = "Delete note",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
  Box(modifier, contentAlignment = Alignment.Center) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        Icons.Outlined.EditNote,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text("No notes yet", style = MaterialTheme.typography.titleMedium)
      Text(
        "Tap + to add one, or ask an agent.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun NotesPreview() {
  NoteFunctionsTheme {
    NotesScreen(
      state = NotesUiState(
        notes = listOf(
          Note(1, "Groceries", "Milk, eggs, bread"),
          Note(2, "Standup", "Demo AppFunctions to the team"),
        ),
        isLoading = false,
      ),
      onEvent = {},
      onAddNote = {},
      onEditNote = {},
    )
  }
}
