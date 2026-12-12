package org.example.project.ui.competencia

import org.example.project.R
import org.example.project.model.PenalizacionTiempo
import org.example.project.platform.textoApp

internal fun nombreRonda(nombre: String): String = when (nombre) {
    "Primera ronda" -> textoApp(R.string.competir_ronda_primera, nombre)
    "Segunda ronda" -> textoApp(R.string.competir_ronda_segunda, nombre)
    "Semifinal" -> textoApp(R.string.competir_ronda_semifinal, nombre)
    "Final" -> textoApp(R.string.competir_ronda_final, nombre)
    else -> nombre
}

internal fun nombrePenalizacion(penalizacion: PenalizacionTiempo): String = when (penalizacion) {
    PenalizacionTiempo.NINGUNA -> textoApp(R.string.competir_sin_penalizacion, penalizacion.titulo)
    else -> penalizacion.titulo
}
