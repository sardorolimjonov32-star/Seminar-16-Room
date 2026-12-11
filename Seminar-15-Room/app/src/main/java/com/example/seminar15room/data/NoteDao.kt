package com.example.seminar15room.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(note: Note): Long

    @Insert
    suspend fun insertAll(notes: List<Note>): List<Long>

    @Update
    suspend fun update(note: Note): Int

    @Delete
    suspend fun delete(note: Note): Int

    @Query("DELETE FROM Note WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM Note ORDER BY created_at DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM Note WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM Note WHERE title LIKE '%' || :q || '%' ORDER BY created_at DESC")
    fun search(q: String): Flow<List<Note>>

    @Query("SELECT COUNT(*) FROM Note")
    suspend fun count(): Int

    @Query("SELECT * FROM Note WHERE created_at > :timestamp")
    suspend fun createdAfter(timestamp: Long): List<Note>

    @Query("SELECT * FROM Note ORDER BY pinned DESC, created_at DESC")
    fun observePinnedFirst(): Flow<List<Note>>

    @Transaction
    @Query("SELECT * FROM Notebook")
    fun observeNotebooksWithNotes(): Flow<List<NotebookWithNotes>>

    @Transaction
    @Query("SELECT * FROM Note WHERE id = :noteId")
    suspend fun noteWithTags(noteId: Long): NoteWithTags?

    @Transaction
    @Query("SELECT * FROM Tag WHERE id = :tagId")
    suspend fun tagWithNotes(tagId: Long): TagWithNotes?

    @Insert suspend fun insertNotebook(notebook: Notebook): Long
    @Insert suspend fun insertTag(tag: Tag): Long
    @Insert suspend fun insertCrossRefs(refs: List<NoteTagCrossRef>)
    @Upsert suspend fun upsert(note: Note)
    @Query("DELETE FROM Note") suspend fun clearNotes()
}
