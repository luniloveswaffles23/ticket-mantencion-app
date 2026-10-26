package com.example.aplicacionsolicituddetickets.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentoDao {
    @Insert
    suspend fun insertar(documento: Documento)

    @Query("SELECT * FROM documentos WHERE usuarioId = :usuarioId ORDER BY id DESC")
    fun listar(usuarioId: Int): Flow<List<Documento>>

    @Delete
    suspend fun eliminar(documento: Documento)
}