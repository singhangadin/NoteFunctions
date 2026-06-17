package `in`.singhangad.notefunctions.presentation.editor

/** Immutable state for the new/edit screen (the "Model" in MVI). */
data class NoteEditorUiState(
  val noteId: Int? = null,
  val title: String = "",
  val content: String = "",
  val isLoading: Boolean = false,
  /** Flips to true once a save succeeds, signalling the screen to navigate back. */
  val isSaved: Boolean = false,
) {
  val isEditing: Boolean get() = noteId != null
  val canSave: Boolean get() = title.isNotBlank()
}

/** User intents for the editor screen. */
sealed interface NoteEditorEvent {
  data class Load(val noteId: Int?) : NoteEditorEvent
  data class TitleChanged(val value: String) : NoteEditorEvent
  data class ContentChanged(val value: String) : NoteEditorEvent
  data object Save : NoteEditorEvent
}
