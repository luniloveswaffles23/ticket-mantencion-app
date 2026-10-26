package com.example.aplicacionsolicituddetickets

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacionsolicituddetickets.data.AppDatabase
import com.example.aplicacionsolicituddetickets.data.Documento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class DocumentosViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.obtener(application).documentoDao()

    fun documentos(usuarioId: Int): Flow<List<Documento>> = dao.listar(usuarioId)

    fun agregar(usuarioId: Int, nombre: String, uri: String, tipo: String) {
        viewModelScope.launch {
            dao.insertar(Documento(usuarioId = usuarioId, nombre = nombre, uri = uri, tipo = tipo))
        }
    }

    fun eliminar(documento: Documento) {
        viewModelScope.launch { dao.eliminar(documento) }
    }
}