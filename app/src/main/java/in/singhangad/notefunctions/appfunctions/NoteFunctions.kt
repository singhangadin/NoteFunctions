package `in`.singhangad.notefunctions.appfunctions

import androidx.appfunctions.AppFunctionContext
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.service.AppFunction
import `in`.singhangad.notefunctions.domain.usecase.CreateNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.DeleteNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.EditNoteUseCase
import `in`.singhangad.notefunctions.domain.usecase.GetNotesUseCase
import javax.inject.Inject

/**
 * The capabilities this app exposes to AI agents. Hilt builds it (`@Inject`
 * constructor) and the application registers it as the factory for the enclosing
 * class — see `NoteFunctionsApplication`.
 *
 * Each function delegates to a domain use case, so the agent path and the UI path
 * share the exact same business logic.
 */
class NoteFunctions @Inject constructor(
  private val getNotes: GetNotesUseCase,
  private val createNote: CreateNoteUseCase,
  private val editNote: EditNoteUseCase,
  private val deleteNote: DeleteNoteUseCase,
) {

  /**
   * Lists every note the user has saved.
   *
   * @param appFunctionContext The context in which the AppFunction is executed.
   * @return All notes, or null when there are none yet.
   */
  @AppFunction(isDescribedByKDoc = true)
  suspend fun listNotes(appFunctionContext: AppFunctionContext): List<Note>? =
    getNotes().map { it.toAppFunctionNote() }.ifEmpty { null }

  /**
   * Creates a new note and returns it.
   *
   * @param appFunctionContext The context in which the AppFunction is executed.
   * @param title The title of the note.
   * @param content The body text of the note.
   */
  @AppFunction(isDescribedByKDoc = true)
  suspend fun createNote(
    appFunctionContext: AppFunctionContext,
    title: String,
    content: String,
  ): Note = try {
    createNote.invoke(title, content).toAppFunctionNote()
  } catch (e: CreateNoteUseCase.BlankTitleException) {
    // Predefined exceptions tell the agent *why* a call failed so it can recover.
    throw AppFunctionInvalidArgumentException(e.message ?: "Invalid note.")
  }

  /**
   * Edits an existing note. Only the non-null fields are changed.
   *
   * @param appFunctionContext The context in which the AppFunction is executed.
   * @param noteId The id of the note to edit.
   * @param title The new title, or null to keep the current one.
   * @param content The new content, or null to keep the current one.
   */
  @AppFunction(isDescribedByKDoc = true)
  suspend fun editNote(
    appFunctionContext: AppFunctionContext,
    noteId: Int,
    title: String?,
    content: String?,
  ): Note = editNote.invoke(noteId, title, content)?.toAppFunctionNote()
    ?: throw AppFunctionElementNotFoundException("No note found with id = $noteId")

  /**
   * Deletes a note permanently.
   *
   * @param appFunctionContext The context in which the AppFunction is executed.
   * @param noteId The id of the note to delete.
   */
  @AppFunction(isDescribedByKDoc = true)
  suspend fun deleteNote(
    appFunctionContext: AppFunctionContext,
    noteId: Int,
  ) {
    if (!deleteNote.invoke(noteId)) {
      throw AppFunctionElementNotFoundException("No note found with id = $noteId")
    }
  }
}
