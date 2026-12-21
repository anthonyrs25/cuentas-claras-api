package com.suda.cuentasclaras.auditoria

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.time.OffsetDateTime
import java.util.UUID

interface AuditoriaRepositorio : JpaRepository<Auditoria, UUID> {
    fun countByUsuarioIdAndAccionAndFechaAfter(usuarioId: UUID, accion: AccionAuditoria, desde: OffsetDateTime): Long
    fun findFirstByUsuarioIdAndAccionOrderByFechaDesc(usuarioId: UUID, accion: AccionAuditoria): Auditoria?
    fun findByUsuarioIdOrderByFechaDesc(usuarioId: UUID, paginacion: Pageable): Page<Auditoria>
    fun findAllByOrderByFechaDesc(paginacion: Pageable): Page<Auditoria>
}