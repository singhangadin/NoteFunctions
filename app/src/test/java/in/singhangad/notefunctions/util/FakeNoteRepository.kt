package `in`.singhangad.notefunctions.util

import `in`.singhangad.notefunctions.domain.model.Note
import `in`.singhangad.notefunctions.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory NoteRepository for unit tests — no Room, no Android. */
class FakeNoteRepository(initial: List<Note> = emptyList()) : NoteRepository {

  private val state = MutableStateFlow(initial)
  private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1

  override fun observeNotes(): Flow<List<Note>> = state

  override suspend fun getAll(): List<Note> = state.value

  override suspend fun find(id: Int): Note? = state.value.firstOrNull { it.id == id }

  override suspend fun create(title: String, content: String): Note {
    val note = Note(id = nextId++, title = title, content = content)
    state.value = state.value + note
    return note
  }

  override suspend fun update(id: Int, title: String?, content: String?): Note? {
    val existing = find(id) ?: return null
    val updated = existing.copy(
      title = title ?: existing.title,
      content = content ?: existing.content,
    )
    state.value = state.value.map { if (it.id == id) updated else it }
    return updated
  }

  override suspend fun delete(id: Int): Boolean {
    val before = state.value
    state.value = before.filterNot { it.id == id }
    return state.value.size != before.size
  }
}
