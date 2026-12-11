package com.example.seminar15room.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.seminar15room.data.Note
import com.example.seminar15room.data.NoteRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class SortOrder { DATE_NEWEST, TITLE, PINNED_FIRST }

class NoteViewModel(private val repository: NoteRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val sortOrder = MutableStateFlow(SortOrder.DATE_NEWEST)

    @OptIn(FlowPreview::class)
    val notes: StateFlow<List<Note>> = query
        .debounce(300)
        .flatMapLatest { term -> if (term.isBlank()) repository.notes() else repository.search(term) }
        .combine(sortOrder) { items, order ->
            when (order) {
                SortOrder.DATE_NEWEST -> items.sortedByDescending { it.createdAt }
                SortOrder.TITLE -> items.sortedBy { it.title.lowercase() }
                SortOrder.PINNED_FIRST -> items.sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.createdAt })
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun search(value: String) { query.value = value }
    fun sort(value: SortOrder) { sortOrder.value = value }

    fun add(title: String) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { repository.add(title) }
                _message.value = "Note added"
            } catch (e: IllegalArgumentException) {
                _message.value = e.message
            }
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch(Dispatchers.IO) { repository.delete(note.id) }
    }
}
