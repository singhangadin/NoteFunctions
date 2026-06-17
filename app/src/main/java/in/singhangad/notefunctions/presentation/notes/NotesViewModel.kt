package `in`.singhangad.notefunctions.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.singhangad.notefunctions.domain.usecase.DeleteNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.ObserveNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * MVI ViewModel for the notes list: observes notes, handles deletion. Creating and
 * editing live on their own screen ([NoteEditorViewModel]).
 */
@HiltViewModel
class NotesViewModel @Inject constructor(
  observeNotes: ObserveNotesUseCase,
  private val deleteNote: DeleteNoteUseCase,
) : ViewModel() {

  private val _uiState = MutableStateFlow(NotesUiState())
  val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

  init {
    observeNotes()
      .onEach { notes -> _uiState.update { it.copy(notes = notes, isLoading = false) } }
      .launchIn(viewModelScope)
  }

  fun onEvent(event: NotesEvent) {
    when (event) {
      is NotesEvent.DeleteNote -> viewModelScope.launch { deleteNote(event.id) }
    }
  }
}
