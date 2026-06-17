package `in`.singhangad.notefunctions.domain.usecase

import `in`.singhangad.notefunctions.domain.model.Note
import `in`.singhangad.notefunctions.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observe the live list of notes (UI). */
class ObserveNotesUseCase @Inject constructor(private val repository: NoteRepository) {
  operator fun invoke(): Flow<List<Note>> = repository.observeNotes()
}

/** Snapshot of all notes (used by the listNotes AppFunction). */
class GetNotesUseCase @Inject constructor(private val repository: NoteRepository) {
  suspend operator fun invoke(): List<Note> = repository.getAll()
}

/** A single note by id, or null if it doesn't exist (used by the editor screen). */
class GetNoteUseCase @Inject constructor(private val repository: NoteRepository) {
  suspend operator fun invoke(id: Int): Note? = repository.find(id)
}

/** Create a note. Title is required; blank titles are rejected. */
class CreateNoteUseCase @Inject constructor(private val repository: NoteRepository) {
  class BlankTitleException : IllegalArgumentException("A note title must not be blank.")

  suspend operator fun invoke(title: String, content: String): Note {
    val cleanTitle = title.trim()
    if (cleanTitle.isEmpty()) throw BlankTitleException()
    return repository.create(cleanTitle, content.trim())
  }
}

/** Edit a note; only non-null fields change. Null result means "not found". */
class EditNoteUseCase @Inject constructor(private val repository: NoteRepository) {
  suspend operator fun invoke(id: Int, title: String?, content: String?): Note? =
    repository.update(id, title?.trim(), content?.trim())
}

/** Delete a note. Returns true if something was removed. */
class DeleteNoteUseCase @Inject constructor(private val repository: NoteRepository) {
  suspend operator fun invoke(id: Int): Boolean = repository.delete(id)
}
