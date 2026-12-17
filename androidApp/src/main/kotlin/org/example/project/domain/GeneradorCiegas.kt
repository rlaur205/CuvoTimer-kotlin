package org.example.project.domain

internal object GeneradorCiegas {
    init {
        System.loadLibrary("cuvo_square_one")
    }

    fun ajuste3x3(orientacion: Int): IntArray =
        checkNotNull(ajusteNativo(orientacion)) { "No se pudo calcular la orientación de 3×3 BLD." }

    fun formatear(tamano: Int, orientacion: Int, cuerpo: String): String? =
        checkNotNull(formatearNativo(tamano, orientacion, cuerpo)) {
            "No se pudo formar la mezcla de ${tamano}×${tamano} BLD."
        }.takeIf { it.isNotEmpty() }

    private external fun ajusteNativo(orientacion: Int): IntArray?
    private external fun formatearNativo(tamano: Int, orientacion: Int, cuerpo: String): String?
}
