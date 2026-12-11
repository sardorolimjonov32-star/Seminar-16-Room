package com.example.seminar15room

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.seminar15room.data.*
import com.example.seminar15room.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.getInstance(this).noteDao()
        val factory = NoteViewModelFactory(NoteRepository(dao))
        setContent {
            MaterialTheme {
                val vm: NoteViewModel = viewModel(factory = factory)
                NotesScreen(vm)
            }
        }
    }
}

@Composable
private fun NotesScreen(vm: NoteViewModel) {
    val notes by vm.notes.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("My Notes", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = search, onValueChange = { search = it; vm.search(it) },
            label = { Text("Search notes") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = title, onValueChange = { title = it },
            label = { Text("New note title") }, modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { vm.add(title); title = "" }, modifier = Modifier.padding(top = 8.dp)) {
            Text("Add note")
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(notes, key = { it.id }) { note ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(note.title, style = MaterialTheme.typography.titleMedium)
                            Text(note.body.ifBlank { "No description" })
                        }
                        TextButton(onClick = { vm.delete(note) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}
