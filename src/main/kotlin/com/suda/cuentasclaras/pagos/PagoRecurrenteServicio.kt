package com.suda.cuentasclaras.pagos

import com.suda.cuentasclaras.categorias.CategoriaServicio
import com.suda.cuentasclaras.compartido.error.RecursoNoEncontrado
import com.suda.cuentasclaras.cuentas.CuentaServicio
import com.suda.cuentasclaras.movimientos.Movimiento
import com.suda.cuentasclaras.movimientos.MovimientoRepositorio
import com.suda.cuentasclaras.movimientos.MovimientoRespuesta
import com.suda.cuentasclaras.movimientos.aMovimientoRespuesta
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

@Service
class PagoRecurrenteServicio(
    private val pagoRecurrenteRepositorio: PagoRecurrenteRepositorio,
    private val movimientoRepositorio: MovimientoRepositorio,
    private val cuentaServicio: CuentaServicio,
    private val categoriaServicio: CategoriaServicio,
) {

    @Transactional
    fun crear(usuarioId: UUID, solicitud: SolicitudPagoRecurrente): PagoRecurrenteRespuesta {
        val pago = PagoRecurrente(
            cuenta = cuentaServicio.buscarPropia(usuarioId, requireNotNull(solicitud.cuentaId)),
            categoria = categoriaServicio.buscarPropia(usuarioId, requireNotNull(solicitud.categoriaId)),
            nombre = solicitud.nombre.trim(),
            monto = requireNotNull(solicitud.monto),
            frecuencia = requireNotNull(solicitud.frecuencia),
            proximaFecha = requireNotNull(solicitud.proximaFecha),
        )
        return pagoRecurrenteRepositorio.save(pago).aPagoRespuesta()
    }

    @Transactional(readOnly = true)
    fun listar(usuarioId: UUID): List<PagoRecurrenteRespuesta> =
        pagoRecurrenteRepositorio.listarDe(usuarioId).map { it.aPagoRespuesta() }

    @Transactional(readOnly = true)
    fun proximos(usuarioId: UUID): List<PagoRecurrenteRespuesta> =
        pagoRecurrenteRepositorio
            .proximos(usuarioId, EstadoPago.ACTIVO, LocalDate.now().plusDays(DIAS_PROXIMOS))
            .map { it.aPagoRespuesta() }

    @Transactional(readOnly = true)
    fun obtener(usuarioId: UUID, id: UUID): PagoRecurrenteRespuesta = buscarPropio(usuarioId, id).aPagoRespuesta()

    @Transactional
    fun confirmar(usuarioId: UUID, id: UUID): MovimientoRespuesta {
        val pago = buscarPropio(usuarioId, id)
        val fechaCuota = pago.confirmar()
        val movimiento = Movimiento(
            cuenta = pago.cuenta,
            categoria = pago.categoria,
            monto = pago.monto,
            fecha = fechaCuota,
            descripcion = pago.nombre,
            pagoRecurrenteId = pago.id,
        )
        return movimientoRepositorio.save(movimiento).aMovimientoRespuesta()
    }

    @Transactional
    fun omitir(usuarioId: UUID, id: UUID): PagoRecurrenteRespuesta = cambiar(usuarioId, id, PagoRecurrente::omitir)

    @Transactional
    fun pausar(usuarioId: UUID, id: UUID): PagoRecurrenteRespuesta = cambiar(usuarioId, id, PagoRecurrente::pausar)

    @Transactional
    fun reactivar(usuarioId: UUID, id: UUID): PagoRecurrenteRespuesta = cambiar(usuarioId, id, PagoRecurrente::reactivar)

    @Transactional
    fun finalizar(usuarioId: UUID, id: UUID): PagoRecurrenteRespuesta = cambiar(usuarioId, id, PagoRecurrente::finalizar)

    private fun cambiar(usuarioId: UUID, id: UUID, accion: (PagoRecurrente) -> Unit): PagoRecurrenteRespuesta {
        val pago = buscarPropio(usuarioId, id)
        accion(pago)
        return pago.aPagoRespuesta()
    }

    private fun buscarPropio(usuarioId: UUID, id: UUID): PagoRecurrente =
        pagoRecurrenteRepositorio.buscarPropio(id, usuarioId) ?: throw RecursoNoEncontrado("El pago recurrente no existe")

    companion object {
        private const val DIAS_PROXIMOS = 7L
    }
}