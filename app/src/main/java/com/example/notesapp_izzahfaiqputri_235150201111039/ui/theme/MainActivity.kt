package com.example.notesapp_izzahfaiqputri_235150201111039.ui.theme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notesapp_izzahfaiqputri_235150201111039.model.Note

class MainActivity : ComponentActivity() {

    private val noteViewModel: NoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                NotesScreen(noteViewModel)
            }
        }
        noteViewModel.fetchNotes()
    }
}

@Composable
fun NotesScreen(noteViewModel: NoteViewModel) {

    val notes by noteViewModel.notes.observeAsState(emptyList())
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedNote by remember { mutableStateOf<Note?>(null) }

    // Efek samping untuk mengisi kolom input saat catatan dipilih
    LaunchedEffect(selectedNote) {
        if (selectedNote != null) {
            title = selectedNote!!.title
            content = selectedNote!!.content
        } else {
            title = ""
            content = ""
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = if (selectedNote == null) "Tambah Catatan Baru" else "Edit Catatan", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Judul Catatan") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Isi Catatan") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            if (title.isNotBlank() && content.isNotBlank()) {
                val updatedNote = Note(title = title, content = content)
                if (selectedNote != null && selectedNote!!.id != null) {
                    noteViewModel.updateNote(selectedNote!!.id!!, updatedNote)
                } else {
                    noteViewModel.addNote(updatedNote)
                }
                selectedNote = null // Reset pilihan setelah disimpan
            }
        }) {
            Text(if (selectedNote == null) "Simpan Catatan" else "Perbarui Catatan")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tombol untuk membatalkan edit dan kembali ke mode tambah
        if (selectedNote != null) {
            TextButton(onClick = { selectedNote = null }) {
                Text("Batalkan Edit")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(text = "Daftar Catatan", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        notes.forEach { note ->
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)) {
                Row(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = note.title, style = MaterialTheme.typography.titleMedium)
                        Text(text = note.content, style = MaterialTheme.typography.bodyMedium)
                    }

                    Row {
                        IconButton(onClick = { selectedNote = note }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Catatan")
                        }
                        IconButton(onClick = { note.id?.let { noteViewModel.deleteNote(it) } }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Hapus Catatan")
                        }
                    }
                }
            }
        }
    }
}