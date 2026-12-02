package org.example.project.ui.ajustes

import org.example.project.theme.TemaApp

private val nombresEnIngles = mapOf(
    "claro" to "Light",
    "titanio" to "Titanium",
    "arena" to "Sand",
    "glaciar" to "Glacier",
    "lavanda" to "Lavender",
    "menta" to "Mint",
    "oscuro" to "Dark",
    "grafito" to "Coal",
    "azulNoche" to "Night",
    "oceano" to "Ocean",
    "bosque" to "Forest",
    "neon" to "Neon",
    "cosmico" to "Cosmic",
    "cereza" to "Cherry",
    "atardecer" to "Sunset",
    "volcan" to "Volcano",
)

internal fun nombreTema(tema: TemaApp?, enIngles: Boolean): String =
    if (enIngles) {
        if (tema == null) "System" else nombresEnIngles[tema.id] ?: tema.nombre
    } else {
        tema?.nombre ?: "Sistema"
    }
