package com.example.seminar15room.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val dao: NoteDao) {
    fun notes(): Flow<List<Note>> = dao.observeAll()
    fun search(query: String): Flow<List<Note>> = dao.search(query)
    suspend fun add(title: String, body: String = ""): Long {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "Title cannot be blank." }
        require(cleanTitle.length <= 100) { "Title must be 100 characters or fewer." }
        return dao.insert(Note(title = cleanTitle, body = body))
    }
    suspend fun delete(id: Long) { dao.deleteById(id) }
}
