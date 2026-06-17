package `in`.singhangad.notefunctions.presentation.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun NoteEditorScreen(
  noteId: Int?,
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: NoteEditorViewModel = hiltViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(noteId) { viewModel.onEvent(NoteEditorEvent.Load(noteId)) }
  LaunchedEffect(state.isSaved) { if (state.isSaved) onDone() }

  NoteEditorScreen(state = state, onEvent = viewModel::onEvent, onBack = onDone, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NoteEditorScreen(
  state: NoteEditorUiState,
  onEvent: (NoteEditorEvent) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = { Text(if (state.isEditing) "Edit note" else "New note") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          TextButton(
            onClick = { onEvent(NoteEditorEvent.Save) },
            enabled = state.canSave,
          ) { Text("Save") }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      OutlinedTextField(
        value = state.title,
        onValueChange = { onEvent(NoteEditorEvent.TitleChanged(it)) },
        label = { Text("Title") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = state.content,
        onValueChange = { onEvent(NoteEditorEvent.ContentChanged(it)) },
        label = { Text("Content") },
        modifier = Modifier.fillMaxWidth().weight(1f),
      )
    }
  }
}
