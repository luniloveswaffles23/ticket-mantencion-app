package com.example.aplicacionsolicituddetickets.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val clave: String,
    val rol: String = "USUARIO" // "USUARIO" o "ADMIN"
)

val Usuario.esAdmin: Boolean get() = rol == "ADMIN"
