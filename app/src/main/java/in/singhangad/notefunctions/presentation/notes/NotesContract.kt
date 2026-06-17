package `in`.singhangad.notefunctions.presentation.notes

import `in`.singhangad.notefunctions.domain.model.Note

/** The single immutable state the Notes list renders (the "Model" in MVI). */
data class NotesUiState(
  val notes: List<Note> = emptyList(),
  val isLoading: Boolean = true,
) {
  val isEmpty: Boolean get() = !isLoading && notes.isEmpty()
}

/** Things the user can do on the Notes list (the "Intent" in MVI). */
sealed interface NotesEvent {
  data class DeleteNote(val id: Int) : NotesEvent
}
