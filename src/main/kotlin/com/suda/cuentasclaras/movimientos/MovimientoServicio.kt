package com.suda.cuentasclaras.movimientos

import com.suda.cuentasclaras.categorias.CategoriaServicio
import com.suda.cuentasclaras.compartido.PaginaRespuesta
import com.suda.cuentasclaras.compartido.aPagina
import com.suda.cuentasclaras.compartido.error.RecursoNoEncontrado
import com.suda.cuentasclaras.cuentas.CuentaServicio
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

@Service
class MovimientoServicio(
    private val movimientoRepositorio: MovimientoRepositorio,
    private val cuentaServicio: CuentaServicio,
    private val categoriaServicio: CategoriaServicio,
) {

    @Transactional
    fun registrar(usuarioId: UUID, solicitud: SolicitudMovimiento): MovimientoRespuesta {
        val cuenta = cuentaServicio.buscarPropia(usuarioId, requireNotNull(solicitud.cuentaId))
        val categoria = categoriaServicio.buscarPropia(usuarioId, requireNotNull(solicitud.categoriaId))
        val movimiento = Movimiento(
            cuenta = cuenta,
            categoria = categoria,
            monto = requireNotNull(solicitud.monto),
            fecha = requireNotNull(solicitud.fecha),
            descripcion = solicitud.descripcion?.trim()?.ifBlank { null },
        )
        return movimientoRepositorio.save(movimiento).aMovimientoRespuesta()
    }

    @Transactional(readOnly = true)
    fun obtener(usuarioId: UUID, id: UUID): MovimientoRespuesta = buscarPropio(usuarioId, id).aMovimientoRespuesta()

    @Transactional
    fun anular(usuarioId: UUID, id: UUID): MovimientoRespuesta {
        val movimiento = buscarPropio(usuarioId, id)
        movimiento.anular()
        return movimiento.aMovimientoRespuesta()
    }

    @Transactional(readOnly = true)
    fun historial(
        usuarioId: UUID,
        cuentaId: UUID?,
        desde: LocalDate?,
        hasta: LocalDate?,
        paginacion: Pageable,
    ): PaginaRespuesta<MovimientoRespuesta> {
        val inicio = desde ?: FECHA_MINIMA
        val fin = hasta ?: FECHA_MAXIMA
        val pagina = if (cuentaId == null) {
            movimientoRepositorio.historial(usuarioId, inicio, fin, paginacion)
        } else {
            cuentaServicio.buscarPropia(usuarioId, cuentaId)
            movimientoRepositorio.historialDeCuenta(cuentaId, inicio, fin, paginacion)
        }
        return pagina.aPagina { it.aMovimientoRespuesta() }
    }

    private fun buscarPropio(usuarioId: UUID, id: UUID): Movimiento =
        movimientoRepositorio.buscarPropio(id, usuarioId) ?: throw RecursoNoEncontrado("El movimiento no existe")

    companion object {
        private val FECHA_MINIMA: LocalDate = LocalDate.of(1900, 1, 1)
        private val FECHA_MAXIMA: LocalDate = LocalDate.of(9999, 12, 31)
    }
}