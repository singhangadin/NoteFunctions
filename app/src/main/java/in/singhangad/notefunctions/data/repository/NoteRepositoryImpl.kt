package `in`.singhangad.notefunctions.data.repository

import `in`.singhangad.notefunctions.data.local.NoteDao
import `in`.singhangad.notefunctions.data.local.NoteEntity
import `in`.singhangad.notefunctions.data.local.toDomain
import `in`.singhangad.notefunctions.domain.model.Note
import `in`.singhangad.notefunctions.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Room-backed implementation of the domain [NoteRepository]. */
class NoteRepositoryImpl @Inject constructor(
  private val dao: NoteDao,
) : NoteRepository {

  override fun observeNotes(): Flow<List<Note>> =
    dao.observeAll().map { rows -> rows.map(NoteEntity::toDomain) }

  override suspend fun getAll(): List<Note> = dao.getAll().map(NoteEntity::toDomain)

  override suspend fun find(id: Int): Note? = dao.findById(id)?.toDomain()

  override suspend fun create(title: String, content: String): Note {
    val id = dao.insert(NoteEntity(title = title, content = content)).toInt()
    return Note(id = id, title = title, content = content)
  }

  override suspend fun update(id: Int, title: String?, content: String?): Note? {
    val existing = dao.findById(id) ?: return null
    val updated = existing.copy(
      title = title ?: existing.title,
      content = content ?: existing.content,
    )
    dao.update(updated)
    return updated.toDomain()
  }

  override suspend fun delete(id: Int): Boolean = dao.deleteById(id) > 0
}
