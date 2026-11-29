package com.example.aplicacionsolicituddetickets

object Validaciones {
    private val CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun nombre(valor: String): String? =
        if (valor.trim().length < 3) "Ingresa tu nombre (mínimo 3 letras)" else null

    fun correo(valor: String): String? =
        if (!CORREO.matches(valor.trim())) "Ingresa un correo válido" else null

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
