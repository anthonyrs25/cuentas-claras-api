package com.suda.cuentasclaras.auth

import java.time.OffsetDateTime
import java.util.UUID

data class SesionRespuesta(
    val id: UUID,
    val dispositivo: String?,
    val iniciadaEn: OffsetDateTime,
    val expiraEn: OffsetDateTime,
)

fun TokenRefresco.aSesionRespuesta() = SesionRespuesta(requireNotNull(id), dispositivo, creadoEn, expiraEn)