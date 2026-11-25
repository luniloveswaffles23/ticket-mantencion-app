package com.example.aplicacionsolicituddetickets

import android.util.Patterns

object Validaciones {
    fun nombre(valor: String): String? =
        if (valor.trim().length < 3) "Ingresa tu nombre (mínimo 3 letras)" else null

    fun correo(valor: String): String? =
        if (!Patterns.EMAIL_ADDRESS.matcher(valor.trim()).matches()) "Ingresa un correo válido" else null

    fun clave(valor: String): String? =
        if (valor.length < 6) "La contraseña debe tener al menos 6 caracteres" else null

    fun confirmar(clave: String, confirmacion: String): String? =
        if (clave != confirmacion) "Las contraseñas no coinciden" else null

    fun problema(valor: String): String? =
        if (valor.trim().length < 3) "Escribe el nombre del problema" else null

    fun descripcion(valor: String): String? =
        if (valor.trim().length < 10) "Describe el problema (mínimo 10 caracteres)" else null

    fun respuesta(valor: String): String? =
        if (valor.trim().length < 3) "Escribe una respuesta" else null
}
