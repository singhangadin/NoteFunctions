package `in`.singhangad.notefunctions.domain.model

/**
 * Core domain entity. Framework-free on purpose: no Room, no serialization, no
 * Android types. Every other layer maps to and from this.
 */
data class Note(
  val id: Int,
  val title: String,
  val content: String,
)
