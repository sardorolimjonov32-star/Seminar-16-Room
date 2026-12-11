package com.example.seminar15room.data

import androidx.room.*

@Entity
data class Notebook(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

enum class Priority { LOW, NORMAL, HIGH }

@Entity(
    indices = [Index("created_at"), Index("notebookId")],
    foreignKeys = [
        ForeignKey(
            entity = Notebook::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    val pinned: Boolean = false,
    val priority: Priority = Priority.NORMAL,
    val notebookId: Long = 1,
    @Ignore val isSelected: Boolean = false
) {
    constructor(
        id: Long,
        title: String,
        body: String,
        createdAt: Long,
        pinned: Boolean,
        priority: Priority,
        notebookId: Long
    ) : this(id, title, body, createdAt, pinned, priority, notebookId, false)
}

@Entity(
    primaryKeys = ["noteId", "tagId"],
    indices = [Index("tagId")],
    foreignKeys = [
        ForeignKey(entity = Note::class, parentColumns = ["id"], childColumns = ["noteId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Tag::class, parentColumns = ["id"], childColumns = ["tagId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class NoteTagCrossRef(val noteId: Long, val tagId: Long)

@Entity
data class Tag(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String)

data class NotebookWithNotes(
    @Embedded val notebook: Notebook,
    @Relation(parentColumn = "id", entityColumn = "notebookId")
    val notes: List<Note>
)

data class NoteWithTags(
    @Embedded val note: Note,
    @Relation(parentColumn = "id", entityColumn = "id", associateBy = Junction(
        value = NoteTagCrossRef::class,
        parentColumn = "noteId",
        entityColumn = "tagId"
    ))
    val tags: List<Tag>
)

data class TagWithNotes(
    @Embedded val tag: Tag,
    @Relation(parentColumn = "id", entityColumn = "id", associateBy = Junction(
        value = NoteTagCrossRef::class,
        parentColumn = "tagId",
        entityColumn = "noteId"
    ))
    val notes: List<Note>
)
