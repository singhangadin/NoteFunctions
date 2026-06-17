package `in`.singhangad.notefunctions.presentation.notes

import `in`.singhangad.notefunctions.domain.model.Note
import `in`.singhangad.notefunctions.domain.usecase.DeleteNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.ObserveNotesUseCase
import `in`.singhangad.notefunctions.util.FakeNoteRepository
import `in`.singhangad.notefunctions.util.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NotesViewModelTest {

  @get:Rule val mainDispatcherRule = MainDispatcherRule()

  private lateinit var repository: FakeNoteRepository
  private lateinit var viewModel: NotesViewModel

  private fun buildViewModel(initial: List<Note> = emptyList()) {
    repository = FakeNoteRepository(initial)
    viewModel = NotesViewModel(
      observeNotes = ObserveNotesUseCase(repository),
      deleteNote = DeleteNoteUseCase(repository),
    )
  }

  @Test
  fun `initial state finishes loading and reflects the repository`() {
    buildViewModel(listOf(Note(1, "Seed", "body")))
    val state = viewModel.uiState.value
    assertFalse(state.isLoading)
    assertEquals(1, state.notes.size)
    assertFalse(state.isEmpty)
  }

  @Test
  fun `empty repository yields the empty state`() {
    buildViewModel()
    assertTrue(viewModel.uiState.value.isEmpty)
  }

  @Test
  fun `DeleteNote removes it from state`() {
    buildViewModel(listOf(Note(1, "Doomed", ""), Note(2, "Keep", "")))
    viewModel.onEvent(NotesEvent.DeleteNote(1))
    val notes = viewModel.uiState.value.notes
    assertEquals(1, notes.size)
    assertEquals(2, notes.first().id)
  }
}
