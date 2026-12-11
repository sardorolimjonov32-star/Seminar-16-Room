package com.example.seminar15room

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.seminar15room.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class NoteDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: NoteDao

    @Before fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries().build()
        dao = db.noteDao()
    }

    @After fun closeDb() { db.close() }

    @Test fun insertAndRead() = runBlocking {
        val notebookId = dao.insertNotebook(Notebook(name = "Personal"))
        val id = dao.insert(Note(title = "First", body = "Body", notebookId = notebookId))
        assertEquals("First", dao.getById(id)?.title)
    }

    @Test fun updateAndDelete() = runBlocking {
        val notebookId = dao.insertNotebook(Notebook(name = "Personal"))
        val id = dao.insert(Note(title = "Before", body = "", notebookId = notebookId))
        val note = dao.getById(id)!!
        assertEquals(1, dao.update(note.copy(title = "After")))
        assertEquals("After", dao.getById(id)?.title)
        assertEquals(1, dao.deleteById(id))
    }

    @Test fun searchFindsTitle() = runBlocking {
        val notebookId = dao.insertNotebook(Notebook(name = "Personal"))
        dao.insert(Note(title = "Kotlin Room", body = "", notebookId = notebookId))
        assertEquals(1, dao.search("Room").first().size)
    }

    @Test fun upsertInsertsOrUpdates() = runBlocking {
        val notebookId = dao.insertNotebook(Notebook(name = "Personal"))
        val id = dao.insert(Note(title = "Old", body = "", notebookId = notebookId))
        dao.upsert(dao.getById(id)!!.copy(title = "New"))
        assertEquals("New", dao.getById(id)?.title)
    }
}
