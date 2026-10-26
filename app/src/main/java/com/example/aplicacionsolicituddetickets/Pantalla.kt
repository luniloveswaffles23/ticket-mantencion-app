package com.example.aplicacionsolicituddetickets

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Pantalla(val ruta: String, val titulo: String, val icono: ImageVector) {
    object Inicio : Pantalla("inicio", "Inicio", Icons.Default.Home)
    object NuevoTicket : Pantalla("nuevo_ticket", "Nuevo", Icons.Default.Add)
    object MisTickets : Pantalla("mis_tickets", "Tickets", Icons.AutoMirrored.Filled.List)
    object Documentos : Pantalla("documentos", "Documentos", Icons.Default.Description)
}