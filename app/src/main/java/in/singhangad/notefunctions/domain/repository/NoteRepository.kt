package `in`.singhangad.notefunctions.domain.repository

import `in`.singhangad.notefunctions.domain.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * The domain's contract for note storage. The implementation lives in the data
 * layer; domain and presentation depend only on this interface.
 */
interface NoteRepository {
  fun observeNotes(): Flow<List<Note>>
  suspend fun getAll(): List<Note>
  suspend fun find(id: Int): Note?
  suspend fun create(title: String, content: String): Note
  suspend fun update(id: Int, title: String?, content: String?): Note?
  suspend fun delete(id: Int): Boolean
}
