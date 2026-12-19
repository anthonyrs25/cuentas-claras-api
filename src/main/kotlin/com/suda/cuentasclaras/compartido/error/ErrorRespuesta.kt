package com.suda.cuentasclaras.compartido.error

import java.time.OffsetDateTime

data class ErrorRespuesta(
    val codigo: String,
    val mensaje: String,
    val detalles: Map<String, String> = emptyMap(),
    val fecha: OffsetDateTime = OffsetDateTime.now(),
)