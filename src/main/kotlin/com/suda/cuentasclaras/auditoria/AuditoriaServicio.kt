package com.suda.cuentasclaras.auditoria

import com.suda.cuentasclaras.compartido.PaginaRespuesta
import com.suda.cuentasclaras.compartido.aPagina
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.OffsetDateTime
import java.util.UUID

@Service
class AuditoriaServicio(private val auditoriaRepositorio: AuditoriaRepositorio) {

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun registrar(usuarioId: UUID?, accion: AccionAuditoria, ip: String?) {
        auditoriaRepositorio.save(Auditoria(usuarioId, accion, ip))
    }

    @Transactional(readOnly = true)
    fun intentosFallidosRecientes(usuarioId: UUID, ventana: Duration): Long {
        val inicioVentana = OffsetDateTime.now().minus(ventana)
        val ultimoAcceso = auditoriaRepositorio
            .findFirstByUsuarioIdAndAccionOrderByFechaDesc(usuarioId, AccionAuditoria.LOGIN)?.fecha
        val desde = if (ultimoAcceso != null && ultimoAcceso.isAfter(inicioVentana)) ultimoAcceso else inicioVentana
        return auditoriaRepositorio.countByUsuarioIdAndAccionAndFechaAfter(usuarioId, AccionAuditoria.LOGIN_FALLIDO, desde)
    }

    @Transactional(readOnly = true)
    fun actividadDe(usuarioId: UUID, paginacion: Pageable): PaginaRespuesta<AuditoriaRespuesta> =
        auditoriaRepositorio.findByUsuarioIdOrderByFechaDesc(usuarioId, paginacion).aPagina { it.aRespuesta() }

    @Transactional(readOnly = true)
    fun todas(paginacion: Pageable): PaginaRespuesta<AuditoriaRespuesta> =
        auditoriaRepositorio.findAllByOrderByFechaDesc(paginacion).aPagina { it.aRespuesta() }
}