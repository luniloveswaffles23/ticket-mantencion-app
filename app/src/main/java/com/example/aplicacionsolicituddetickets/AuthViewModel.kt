package com.example.aplicacionsolicituddetickets

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacionsolicituddetickets.data.Usuario
import kotlinx.coroutines.launch

// Quien se registre con este correo queda como ADMIN (lo define el microservicio)
const val CORREO_ADMIN = "admin@colegio.cl"

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = Servicios.auth(application)

    // Si ya había una sesión guardada, la app abre directo en Inicio
    var usuarioActual by mutableStateOf(repositorio.usuarioGuardado())
        private set

    // onResultado recibe null si todo salió bien, o el mensaje de error
    fun registrar(nombre: String, correo: String, clave: String, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            val resultado = repositorio.registrar(nombre, correo, clave)
            onResultado(resultado.exceptionOrNull()?.message)
        }
    }

    fun iniciarSesion(correo: String, clave: String, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            repositorio.iniciarSesion(correo, clave)
                .onSuccess { usuario: Usuario ->
                    usuarioActual = usuario
                    onResultado(null)
                }
                .onFailure { onResultado(it.message ?: "No se pudo iniciar sesión") }
        }
    }

    fun cerrarSesion() {
        usuarioActual = null
        viewModelScope.launch { repositorio.cerrarSesion() }
    }
}
