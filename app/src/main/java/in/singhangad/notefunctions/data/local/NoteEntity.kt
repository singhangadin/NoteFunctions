package `in`.singhangad.notefunctions.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import `in`.singhangad.notefunctions.domain.model.Note

/** Room persistence model. Mapped to/from the domain [Note] in the data layer. */
@Entity(tableName = "notes")
data class NoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val content: String,
)

fun NoteEntity.toDomain(): Note = Note(id = id, title = title, content = content)
