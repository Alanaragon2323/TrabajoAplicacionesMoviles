package com.example.tareasaplicaciones


import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.database.*


// Clase principal
class MainActivity : ComponentActivity() {
    private lateinit var database: DatabaseReference
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database =
            FirebaseDatabase.getInstance().getReference("tareas")
        setContent {
            MaterialTheme {
                TareasScreen(database)
            }
        }
    }
}
@Composable
fun TareasScreen(database: DatabaseReference) {
    var texto by remember { mutableStateOf("") }
    var tareas by remember { mutableStateOf(listOf<Tarea>()) }
    LaunchedEffect(Unit) {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lista = mutableListOf<Tarea>()
                for (data in snapshot.children) {
                    val tarea = data.getValue(Tarea::class.java)
                    if (tarea != null) lista.add(tarea)
                }
                tareas = lista
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Row {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Nueva tarea") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (texto.isNotEmpty()) {
                    val id = database.push().key!!
                    database.child(id).setValue(Tarea(id, texto))
                    texto = ""
                }
            }) {
                Text("Agregar")
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn {
            items(tareas) { tarea ->
                TareaItem(tarea, onEditar = { nueva ->
                    database.child(tarea.id!!).child("texto").setValue(nueva)
                }, onEliminar = {
                    database.child(tarea.id!!).removeValue()
                })
            }
        }
    }
}

@Composable
fun TareaItem(tarea: Tarea, onEditar: (String) -> Unit, onEliminar: ()
-> Unit) {
    var editando by remember { mutableStateOf(false) }
    var nuevoTexto by remember { mutableStateOf(tarea.texto ?: "") }
    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp)) {
        Column(Modifier.padding(8.dp)) {
            if (editando) {
                OutlinedTextField(
                    value = nuevoTexto,

                    onValueChange = { nuevoTexto = it },
                    label = { Text("Editar tarea") }
                )
                Row {
                    Button(onClick = {
                        onEditar(nuevoTexto)
                        editando = false
                    }) {
                        Text("Guardar")
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { editando = false }) {
                        Text("Cancelar")
                    }
                }
            } else {
                Text(tarea.texto ?: "")
                Row {
                    TextButton(onClick = { editando = true }) {
                        Text("Editar") }
                    TextButton(onClick = onEliminar) { Text("Eliminar")
                    }
                }
            }
        }
    }
}