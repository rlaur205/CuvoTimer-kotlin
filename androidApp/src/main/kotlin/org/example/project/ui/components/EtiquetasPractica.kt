package org.example.project.ui.components

import org.example.project.R
import org.example.project.model.CriterioSesiones
import org.example.project.model.CriterioTiempos
import org.example.project.model.EventoOption
import org.example.project.platform.textoApp

internal fun tituloCriterio(criterio: CriterioTiempos): String = when (criterio) {
    CriterioTiempos.FECHA -> textoApp(R.string.practica_opcion_fecha, "Fecha")
    CriterioTiempos.TIEMPO -> textoApp(R.string.practica_opcion_tiempo, "Tiempo")
}

internal fun tituloCriterio(criterio: CriterioSesiones): String = when (criterio) {
    CriterioSesiones.FECHA -> textoApp(R.string.practica_opcion_fecha, "Fecha")
    CriterioSesiones.CATEGORIA -> textoApp(R.string.practica_opcion_categoria, "Categoría")
    CriterioSesiones.CANTIDAD -> textoApp(R.string.practica_opcion_cantidad, "Cantidad")
}

internal fun nombreEvento(evento: EventoOption): String = when (evento.nombre) {
    "Normal" -> textoApp(R.string.practica_opcion_normal, "Normal")
    "A ciegas" -> textoApp(R.string.practica_opcion_a_ciegas, "A ciegas")
    "Una mano" -> textoApp(R.string.practica_opcion_una_mano, "Una mano")
    else -> evento.nombre
}
