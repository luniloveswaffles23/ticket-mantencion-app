package com.example.aplicacionsolicituddetickets.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaColores = lightColorScheme(
    primary = AzulOscuro,
    onPrimary = Blanco,
    secondary = Dorado,
    onSecondary = AzulOscuro,
    background = Blanco,
    onBackground = AzulOscuro,
    surface = Blanco,
    onSurface = AzulOscuro
)

@Composable
fun AplicacionSolicitudDeTicketsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsquemaColores,
        typography = Typography,
        content = content
    )
}