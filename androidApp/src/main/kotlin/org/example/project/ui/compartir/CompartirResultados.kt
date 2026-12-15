package org.example.project.ui.compartir

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.example.project.R
import org.example.project.model.FuenteTimerAjuste
import org.example.project.model.Tiempo
import org.example.project.theme.TemaVisual
import java.io.File
import java.util.UUID

internal class ResultadosFileProvider : FileProvider()

internal suspend fun compartirImagenTiempo(
    context: Context,
    tiempo: Tiempo,
    categoria: String,
    tema: TemaVisual,
    fuenteTimer: FuenteTimerAjuste,
) {
    val file = withContext(Dispatchers.Default) {
        val tarjeta = when {
            tema.esRetro -> TarjetaRetro(context, tema).individual(tiempo, categoria)
            tema.esPlumon -> TarjetaPlumon(context, tema, fuenteTimer).individual(tiempo, categoria)
            tema.esHorizonte -> TarjetaHorizonte(context, tema, fuenteTimer).individual(tiempo, categoria)
            tema.esTerminal -> TarjetaTerminal(context, tema, fuenteTimer).individual(tiempo, categoria)
            tema.esDiario -> TarjetaDiario(context, tema, fuenteTimer).individual(tiempo, categoria)
            tema.esTicket -> TarjetaTicket(context, tema, fuenteTimer).individual(tiempo, categoria)
            tema.esPlano -> TarjetaPlano(context, tema, fuenteTimer).individual(tiempo, categoria)
            tema.esArcade -> TarjetaArcade(context, tema, fuenteTimer).individual(tiempo, categoria)
            else -> TarjetaClasica(context, tema, fuenteTimer).individual(tiempo, categoria)
        }
        guardarTarjetaRenderizada(context, tarjeta)
    }
    compartirArchivo(context, file, "${tiempo.texto(largo = false)} · $categoria · CuvoTimer")
}

internal suspend fun compartirImagenPromedio(
    context: Context,
    titulo: String,
    valor: String,
    categoria: String,
    tiempos: List<Tiempo>,
    esRecord: Boolean,
    mostrarExtremos: Boolean,
    tema: TemaVisual,
    fuenteTimer: FuenteTimerAjuste,
) {
    val file = withContext(Dispatchers.Default) {
        val tarjeta = when {
            tema.esRetro -> TarjetaRetro(context, tema)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
            tema.esPlumon -> TarjetaPlumon(context, tema, fuenteTimer)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
            tema.esHorizonte -> TarjetaHorizonte(context, tema, fuenteTimer)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
            tema.esTerminal -> TarjetaTerminal(context, tema, fuenteTimer)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
            tema.esDiario -> TarjetaDiario(context, tema, fuenteTimer)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
            tema.esTicket -> TarjetaTicket(context, tema, fuenteTimer)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
            tema.esPlano -> TarjetaPlano(context, tema, fuenteTimer)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
            tema.esArcade -> TarjetaArcade(context, tema, fuenteTimer)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
            else -> TarjetaClasica(context, tema, fuenteTimer)
                .promedio(titulo, valor, categoria, tiempos, esRecord, mostrarExtremos)
        }
        guardarTarjetaRenderizada(context, tarjeta)
    }
    compartirArchivo(context, file, "$titulo $valor · $categoria · CuvoTimer")
}

internal fun compartirTextoPromedio(context: Context, texto: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    context.startActivity(Intent.createChooser(send, context.getString(R.string.practica_compartir_promedio_7b332)))
}

private fun guardarTarjetaRenderizada(context: Context, bitmap: Bitmap): File =
    try {
        guardarImagen(context, bitmap)
    } finally {
        bitmap.recycle()
    }

private fun guardarImagen(context: Context, bitmap: Bitmap): File {
    val directory = File(context.cacheDir, "resultados-compartidos")
    check(directory.isDirectory || directory.mkdirs()) { "No se pudo preparar la imagen" }
    val now = System.currentTimeMillis()
    val previous = directory.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() }.orEmpty()
    previous.forEachIndexed { index, file ->
        val age = now - file.lastModified()
        if (age > 24 * 60 * 60 * 1000L || (index >= 30 && age > 60 * 60 * 1000L)) file.delete()
    }
    val file = File(directory, "cuvotimer-${UUID.randomUUID()}.png")
    try {
        file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    } catch (error: Exception) {
        file.delete()
        throw error
    }
    return file
}

private suspend fun compartirArchivo(context: Context, file: File, titulo: String) {
    withContext(Dispatchers.Main) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.resultados", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, titulo)
            clipData = ClipData.newRawUri(context.getString(R.string.practica_scramble_sala), uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, context.getString(R.string.practica_compartir_resultado_6a310)))
    }
}
