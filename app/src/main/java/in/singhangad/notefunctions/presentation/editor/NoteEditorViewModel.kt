package `in`.singhangad.notefunctions.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.singhangad.notefunctions.domain.usecase.CreateNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.EditNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.GetNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * MVI ViewModel for creating or editing a single note. The screen sends a [Load]
 * event once with the route's noteId (null = new); the rest is title/content edits
 * and a [Save] that creates or updates depending on whether we're editing.
 */
@HiltViewModel
class NoteEditorViewModel @Inject constructor(
  private val getNote: GetNoteUseCase,
  private val createNote: CreateNoteUseCase,
  private val editNote: EditNoteUseCase,
) : ViewModel() {

  private val _uiState = MutableStateFlow(NoteEditorUiState())
  val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

  private var loaded = false

  fun onEvent(event: NoteEditorEvent) {
    when (event) {
      is NoteEditorEvent.Load -> load(event.noteId)
      is NoteEditorEvent.TitleChanged -> _uiState.update { it.copy(title = event.value) }
      is NoteEditorEvent.ContentChanged -> _uiState.update { it.copy(content = event.value) }
      NoteEditorEvent.Save -> save()
    }
  }

  private fun load(noteId: Int?) {
    if (loaded) return
    loaded = true
    if (noteId == null) {
      _uiState.update { it.copy(noteId = null) }
      return
    }
    _uiState.update { it.copy(noteId = noteId, isLoading = true) }
    viewModelScope.launch {
      val note = getNote(noteId)
      _uiState.update {
        if (note == null) it.copy(isLoading = false)
        else it.copy(title = note.title, content = note.content, isLoading = false)
      }
    }
  }

  private fun save() {
    val state = _uiState.value
    if (!state.canSave) return
    viewModelScope.launch {
      val id = state.noteId
      if (id == null) {
        createNote(state.title, state.content)
      } else {
        editNote(id, state.title, state.content)
      }
      _uiState.update { it.copy(isSaved = true) }
    }
  }
}
