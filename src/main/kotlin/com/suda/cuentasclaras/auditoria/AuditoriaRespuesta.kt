package com.suda.cuentasclaras.auditoria

import java.time.OffsetDateTime
import java.util.UUID

data class AuditoriaRespuesta(
    val id: UUID,
    val usuarioId: UUID?,
    val accion: AccionAuditoria,
    val ip: String?,
    val fecha: OffsetDateTime,
)

fun Auditoria.aRespuesta() = AuditoriaRespuesta(requireNotNull(id), usuarioId, accion, ip, fecha)