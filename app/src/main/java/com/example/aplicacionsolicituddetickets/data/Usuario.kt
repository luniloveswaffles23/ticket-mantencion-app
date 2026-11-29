package com.example.aplicacionsolicituddetickets.data

/** Usuario en sesión. Las cuentas viven en el microservicio Spring Boot (la clave nunca se guarda en el teléfono). */
data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String // "USUARIO" o "ADMIN"
)

val Usuario.esAdmin: Boolean get() = rol == "ADMIN"
