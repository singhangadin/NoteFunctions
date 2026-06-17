package `in`.singhangad.notefunctions.appfunctions

import androidx.appfunctions.AppFunctionSerializable
import `in`.singhangad.notefunctions.domain.model.Note as DomainNote

/**
 * The agent-facing contract for a note — the boundary type the AppFunctions
 * runtime marshals to the caller. It is deliberately separate from the domain
 * [DomainNote]: the schema is a public API and shouldn't be coupled to internals.
 *
 * With `isDescribedByKDoc = true`, this KDoc becomes part of the schema the agent
 * reads, so it is written for the agent, not just for humans.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class Note(
  /** Stable identifier of the note. Pass this back to edit or delete it. */
  val id: Int,
  /** Short, human-readable title. */
  val title: String,
  /** Body text of the note. */
  val content: String,
)

fun DomainNote.toAppFunctionNote(): Note = Note(id = id, title = title, content = content)
