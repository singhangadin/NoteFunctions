package `in`.singhangad.notefunctions.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

  @Query("SELECT * FROM notes ORDER BY id ASC")
  fun observeAll(): Flow<List<NoteEntity>>

  @Query("SELECT * FROM notes ORDER BY id ASC")
  suspend fun getAll(): List<NoteEntity>

  @Query("SELECT * FROM notes WHERE id = :id")
  suspend fun findById(id: Int): NoteEntity?

  /** Returns the new row id (= the note's id). */
  @Insert
  suspend fun insert(note: NoteEntity): Long

  @Update
  suspend fun update(note: NoteEntity)

  @Query("DELETE FROM notes WHERE id = :id")
  suspend fun deleteById(id: Int): Int
}
