package `in`.singhangad.notefunctions.domain.usecase

import `in`.singhangad.notefunctions.domain.model.Note
import `in`.singhangad.notefunctions.util.FakeNoteRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NoteUseCasesTest {

  private lateinit var repository: FakeNoteRepository
  private lateinit var createNote: CreateNoteUseCase
  private lateinit var editNote: EditNoteUseCase
  private lateinit var deleteNote: DeleteNoteUseCase
  private lateinit var getNotes: GetNotesUseCase

  @Before
  fun setUp() {
    repository = FakeNoteRepository()
    createNote = CreateNoteUseCase(repository)
    editNote = EditNoteUseCase(repository)
    deleteNote = DeleteNoteUseCase(repository)
    getNotes = GetNotesUseCase(repository)
  }

  @Test
  fun `createNote trims input and persists`() = runTest {
    val note = createNote("  Groceries  ", "  milk  ")
    assertEquals("Groceries", note.title)
    assertEquals("milk", note.content)
    assertEquals(listOf(note), getNotes())
  }

  @Test(expected = CreateNoteUseCase.BlankTitleException::class)
  fun `createNote rejects a blank title`() = runTest {
    createNote("   ", "content")
  }

  @Test
  fun `editNote updates only the provided fields`() = runTest {
    val original = createNote("Title", "Content")
    val edited = editNote(original.id, title = "New title", content = null)
    assertEquals("New title", edited?.title)
    assertEquals("Content", edited?.content)
  }

  @Test
  fun `editNote returns null for an unknown id`() = runTest {
    assertNull(editNote(404, "x", "y"))
  }

  @Test
  fun `deleteNote removes the note and reports success`() = runTest {
    val note = createNote("Doomed", "")
    assertTrue(deleteNote(note.id))
    assertTrue(getNotes().isEmpty())
  }

  @Test
  fun `deleteNote returns false when nothing matched`() = runTest {
    assertEquals(false, deleteNote(999))
  }

  @Test
  fun `getNotes returns existing notes`() = runTest {
    repository = FakeNoteRepository(listOf(Note(1, "A", ""), Note(2, "B", "")))
    getNotes = GetNotesUseCase(repository)
    assertEquals(2, getNotes().size)
  }
}
