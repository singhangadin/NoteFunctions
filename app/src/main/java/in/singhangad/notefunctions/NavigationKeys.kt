package `in`.singhangad.notefunctions

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

/** Editor route. A null [noteId] means "new note"; a non-null id means "edit". */
@Serializable data class NoteEditor(val noteId: Int? = null) : NavKey
