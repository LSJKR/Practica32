package com.example.practica32

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.practica32.ui.theme.Practica32Theme
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Practica32Theme {
                CrudFirebase()
            }
        }
    }
}

@Composable
fun CrudFirebase() {
    val db = remember { FirebaseFirestore.getInstance() }
    val usuarios = db.collection("usuarios")

    var id by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var registros by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "CRUD con Firebase",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = id,
            onValueChange = { id = it },
            label = { Text("ID del usuario") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (id.isNotBlank() && nombre.isNotBlank() &&
                    correo.isNotBlank()) {
                    val usuario = hashMapOf(
                        "nombre" to nombre,
                        "correo" to correo
                    )

                    usuarios.document(id.trim()).set(usuario)
                        .addOnSuccessListener {
                            mensaje = "Usuario guardado correctamente"
                        }
                        .addOnFailureListener {
                            mensaje = "Error: ${it.message}"
                        }
                } else {
                    mensaje = "Completa todos los campos"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear usuario")
        }

        Button(
            onClick = {
                usuarios.get()
                    .addOnSuccessListener { resultado ->
                        registros = resultado.documents.joinToString("\n\n") {
                            "ID: ${it.id}\n" +
                                    "Nombre: ${it.getString("nombre")}\n" +
                                    "Correo: ${it.getString("correo")}"
                        }
                        mensaje = "Consulta realizada"
                        if (resultado.isEmpty) {
                            registros = "No hay usuarios registrados"
                        }
                    }
                    .addOnFailureListener {
                        mensaje = "Error: ${it.message}"
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Leer usuarios")
        }

        Button(
            onClick = {
                if (id.isNotBlank() && nombre.isNotBlank() &&
                    correo.isNotBlank()) {
                    usuarios.document(id.trim()).update(
                        mapOf(
                            "nombre" to nombre,
                            "correo" to correo
                        )
                    ).addOnSuccessListener {
                        mensaje = "Usuario actualizado"
                    }.addOnFailureListener {
                        mensaje = "Error: ${it.message}"
                    }
                } else {
                    mensaje = "Completa todos los campos"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar usuario")
        }

        Button(
            onClick = {
                if (id.isNotBlank()) {
                    usuarios.document(id.trim()).delete()
                        .addOnSuccessListener {
                            mensaje = "Operación de eliminación realizada"
                        }
                        .addOnFailureListener {
                            mensaje = "Error: ${it.message}"
                        }
                } else {
                    mensaje = "Ingresa el ID del usuario"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Eliminar usuario")
        }

        Text(mensaje)

        HorizontalDivider()

        Text(
            text = "Usuarios registrados",
            style = MaterialTheme.typography.titleLarge
        )

        Text(registros)
    }
}
