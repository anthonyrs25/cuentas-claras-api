package com.suda.cuentasclaras.usuarios

import java.time.OffsetDateTime
import java.util.UUID

data class UsuarioRespuesta(
    val id: UUID,
    val correo: String,
    val nombre: String,
    val apellido: String,
    val roles: List<String>,
    val creadoEn: OffsetDateTime,
)

fun Usuario.aRespuesta() = UsuarioRespuesta(
    id = requireNotNull(id),
    correo = correo,
    nombre = nombre,
    apellido = apellido,
    roles = roles.map { it.nombre }.sorted(),
    creadoEn = creadoEn,
)