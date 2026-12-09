package org.example.project.platform

data class TextoExportable(val nombre: String, val mime: String, val contenido: String)

typealias GuardarTextoExportable = (TextoExportable, (Result<Boolean>) -> Unit) -> Unit
