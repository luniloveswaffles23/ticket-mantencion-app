package com.example.aplicacionsolicituddetickets

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplicacionsolicituddetickets.data.Documento

private val TIPOS_PERMITIDOS = arrayOf(
    "application/pdf",
    "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
)

private fun nombreDeArchivo(context: Context, uri: Uri): String {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val indice = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (indice >= 0 && cursor.moveToFirst()) return cursor.getString(indice)
    }
    return "documento"
}

@Composable
fun PantallaDocumentos(usuarioId: Int) {
    val context = LocalContext.current
    val viewModel: DocumentosViewModel = viewModel()
    val flujo = remember(usuarioId) { viewModel.documentos(usuarioId) }
    val documentos by flujo.collectAsState(initial = emptyList())
    var docAEliminar by remember { mutableStateOf<Documento?>(null) }

    val selector = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // Algunos proveedores no permiten permiso persistente
            }
            val tipo = context.contentResolver.getType(uri) ?: "application/octet-stream"
            viewModel.agregar(usuarioId, nombreDeArchivo(context, uri), uri.toString(), tipo)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = { selector.launch(TIPOS_PERMITIDOS) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.UploadFile, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Cargar documento (PDF o Word)")
        }

        Spacer(Modifier.padding(8.dp))

        if (documentos.isEmpty()) {
            Text("Aún no has cargado documentos")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(documentos, key = { it.id }) { doc ->
                    val esPdf = doc.tipo == "application/pdf"
                    Card(modifier = Modifier.fillMaxWidth().animateItem()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (esPdf) Icons.Default.PictureAsPdf else Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.nombre, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(if (esPdf) "PDF" else "Word", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(doc.uri), doc.tipo)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: ActivityNotFoundException) {
                                    Toast.makeText(
                                        context,
                                        "No hay una app instalada para abrir este archivo",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } catch (e: SecurityException) {
                                    Toast.makeText(
                                        context,
                                        "No se pudo acceder al archivo. Cárgalo de nuevo",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }) {
                                Icon(Icons.Default.Visibility, contentDescription = "Ver documento")
                            }
                            IconButton(onClick = { docAEliminar = doc }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar documento")
                            }
                        }
                    }
                }
            }
        }
    }

    docAEliminar?.let { doc ->
        AlertDialog(
            onDismissRequest = { docAEliminar = null },
            title = { Text("Eliminar documento") },
            text = { Text("¿Quieres eliminar \"${doc.nombre}\" de tu lista?") },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        context.contentResolver.releasePersistableUriPermission(
                            Uri.parse(doc.uri), Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (e: Exception) {
                        // Si no tenía permiso persistente, no pasa nada
                    }
                    viewModel.eliminar(doc)
                    docAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { docAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}