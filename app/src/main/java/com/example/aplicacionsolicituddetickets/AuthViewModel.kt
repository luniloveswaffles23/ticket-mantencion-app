package com.example.aplicacionsolicituddetickets

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacionsolicituddetickets.data.AppDatabase
import com.example.aplicacionsolicituddetickets.data.Usuario
import kotlinx.coroutines.launch

// Quien se registre con este correo queda como ADMIN
const val CORREO_ADMIN = "admin@colegio.cl"

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.obtener(application).usuarioDao()

    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set

    // onResultado recibe null si todo salió bien, o el mensaje de error
    fun registrar(nombre: String, correo: String, clave: String, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            val correoLimpio = correo.trim().lowercase()
            if (dao.buscarPorCorreo(correoLimpio) != null) {
                onResultado("Ya existe una cuenta con ese correo")
                return@launch
            }
            val rol = if (correoLimpio == CORREO_ADMIN) "ADMIN" else "USUARIO"
            dao.insertar(Usuario(nombre = nombre.trim(), correo = correoLimpio, clave = clave, rol = rol))
            onResultado(null)
        }
    }

    fun iniciarSesion(correo: String, clave: String, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            val usuario = dao.iniciarSesion(correo.trim().lowercase(), clave)
            if (usuario == null) {
                onResultado("Correo o contraseña incorrectos")
            } else {
                usuarioActual = usuario
                onResultado(null)
            }
        }
    }

    fun cerrarSesion() {
        usuarioActual = null
    }
}