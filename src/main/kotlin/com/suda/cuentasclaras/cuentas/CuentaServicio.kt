package com.suda.cuentasclaras.cuentas

import com.suda.cuentasclaras.categorias.TipoCategoria
import com.suda.cuentasclaras.compartido.error.ConflictoDeDatos
import com.suda.cuentasclaras.compartido.error.RecursoNoEncontrado
import com.suda.cuentasclaras.movimientos.MovimientoRepositorio
import com.suda.cuentasclaras.pagos.PagoRecurrenteRepositorio
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
class CuentaServicio(
    private val cuentaRepositorio: CuentaRepositorio,
    private val movimientoRepositorio: MovimientoRepositorio,
    private val pagoRecurrenteRepositorio: PagoRecurrenteRepositorio,
) {

    @Transactional
    fun crear(usuarioId: UUID, solicitud: SolicitudCuenta): CuentaRespuesta {
        val cuenta = cuentaRepositorio.save(
            Cuenta(usuarioId, solicitud.nombre.trim(), requireNotNull(solicitud.tipo), solicitud.saldoInicial),
        )
        return cuenta.aCuentaRespuesta(cuenta.saldoInicial)
    }

    @Transactional(readOnly = true)
    fun listar(usuarioId: UUID): List<CuentaRespuesta> =
        cuentaRepositorio.findByUsuarioIdOrderByCreadoEnAsc(usuarioId).map { it.aCuentaRespuesta(saldoDe(it)) }

    @Transactional(readOnly = true)
    fun obtener(usuarioId: UUID, id: UUID): CuentaRespuesta {
        val cuenta = buscarPropia(usuarioId, id)
        return cuenta.aCuentaRespuesta(saldoDe(cuenta))
    }

    @Transactional(readOnly = true)
    fun saldoTotal(usuarioId: UUID): SaldoTotalRespuesta {
        val cuentas = cuentaRepositorio.findByUsuarioIdOrderByCreadoEnAsc(usuarioId)
        val total = cuentas.fold(BigDecimal.ZERO) { acumulado, cuenta -> acumulado + saldoDe(cuenta) }
        return SaldoTotalRespuesta(total, cuentas.size)
    }

    @Transactional
    fun actualizar(usuarioId: UUID, id: UUID, solicitud: SolicitudCuenta): CuentaRespuesta {
        val cuenta = buscarPropia(usuarioId, id)
        cuenta.nombre = solicitud.nombre.trim()
        cuenta.tipo = requireNotNull(solicitud.tipo)
        cuenta.saldoInicial = solicitud.saldoInicial
        return cuenta.aCuentaRespuesta(saldoDe(cuenta))
    }

    @Transactional
    fun eliminar(usuarioId: UUID, id: UUID) {
        val cuenta = buscarPropia(usuarioId, id)
        if (movimientoRepositorio.existsByCuentaId(id) || pagoRecurrenteRepositorio.existsByCuentaId(id)) {
            throw ConflictoDeDatos("No se puede eliminar una cuenta con movimientos o pagos recurrentes")
        }
        cuentaRepositorio.delete(cuenta)
    }

    fun buscarPropia(usuarioId: UUID, id: UUID): Cuenta =
        cuentaRepositorio.findByIdAndUsuarioId(id, usuarioId) ?: throw RecursoNoEncontrado("La cuenta no existe")

    private fun saldoDe(cuenta: Cuenta): BigDecimal {
        val id = requireNotNull(cuenta.id)
        val ingresos = movimientoRepositorio.sumarPorTipo(id, TipoCategoria.INGRESO) ?: BigDecimal.ZERO
        val gastos = movimientoRepositorio.sumarPorTipo(id, TipoCategoria.GASTO) ?: BigDecimal.ZERO
        return cuenta.saldoInicial + ingresos - gastos
    }
}