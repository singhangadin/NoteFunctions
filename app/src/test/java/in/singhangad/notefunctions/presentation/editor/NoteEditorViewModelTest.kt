package `in`.singhangad.notefunctions.presentation.editor

import `in`.singhangad.notefunctions.domain.model.Note
import `in`.singhangad.notefunctions.domain.usecase.CreateNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.EditNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.GetNoteUseCase
import `in`.singhangad.notefunctions.util.FakeNoteRepository
import `in`.singhangad.notefunctions.util.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class NoteEditorViewModelTest {

  @get:Rule val mainDispatcherRule = MainDispatcherRule()

  private lateinit var repository: FakeNoteRepository
  private lateinit var viewModel: NoteEditorViewModel

  @Before
  fun setUp() {
    repository = FakeNoteRepository(listOf(Note(1, "Existing", "Old body")))
    viewModel = NoteEditorViewModel(
      getNote = GetNoteUseCase(repository),
      createNote = CreateNoteUseCase(repository),
      editNote = EditNoteUseCase(repository),
    )
  }

  @Test
  fun `loading null id starts a blank new note`() {
    viewModel.onEvent(NoteEditorEvent.Load(null))
    val state = viewModel.uiState.value
    assertFalse(state.isEditing)
    assertEquals("", state.title)
  }

  @Test
  fun `loading an existing id populates the fields`() {
    viewModel.onEvent(NoteEditorEvent.Load(1))
    val state = viewModel.uiState.value
    assertTrue(state.isEditing)
    assertEquals("Existing", state.title)
    assertEquals("Old body", state.content)
  }

  @Test
  fun `canSave gates on a non-blank title`() {
    viewModel.onEvent(NoteEditorEvent.Load(null))
    assertFalse(viewModel.uiState.value.canSave)
    viewModel.onEvent(NoteEditorEvent.TitleChanged("Hello"))
    assertTrue(viewModel.uiState.value.canSave)
  }

  @Test
  fun `saving a new note creates it and signals done`() = kotlinx.coroutines.test.runTest {
    viewModel.onEvent(NoteEditorEvent.Load(null))
    viewModel.onEvent(NoteEditorEvent.TitleChanged("Fresh"))
    viewModel.onEvent(NoteEditorEvent.ContentChanged("body"))
    viewModel.onEvent(NoteEditorEvent.Save)

    assertTrue(viewModel.uiState.value.isSaved)
    assertEquals(2, repository.getAll().size)
    assertTrue(repository.getAll().any { it.title == "Fresh" })
  }

  @Test
  fun `saving an edit updates the existing note`() = kotlinx.coroutines.test.runTest {
    viewModel.onEvent(NoteEditorEvent.Load(1))
    viewModel.onEvent(NoteEditorEvent.TitleChanged("Renamed"))
    viewModel.onEvent(NoteEditorEvent.Save)

    assertTrue(viewModel.uiState.value.isSaved)
    assertEquals(1, repository.getAll().size)
    assertEquals("Renamed", repository.find(1)?.title)
  }

  @Test
  fun `saving with a blank title does nothing`() = kotlinx.coroutines.test.runTest {
    viewModel.onEvent(NoteEditorEvent.Load(null))
    viewModel.onEvent(NoteEditorEvent.Save)
    assertFalse(viewModel.uiState.value.isSaved)
    assertEquals(1, repository.getAll().size)
  }
}
